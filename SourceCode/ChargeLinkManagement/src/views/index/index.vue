<template>
  <div class="map-container">
    <el-card shadow="never" class="map-card">
      <template #header>
        <div class="map-header">
          <span class="map-title">充电站地图</span>
          <div class="map-controls">
            <el-button type="primary" size="small" @click="getCurrentLocation">
              <el-icon>
                <Location />
              </el-icon>
              定位当前位置
            </el-button>
            <el-button type="info" size="small" @click="showLocationSearch = true">
              <el-icon>
                <Search />
              </el-icon>
              搜索地址
            </el-button>
            <el-button type="success" size="small" @click="searchNearbyStations">
              <el-icon>
                <Search />
              </el-icon>
              搜索附近充电站
            </el-button>
            <el-button type="warning" size="small" @click="toggleRidingPanel" :disabled="!selectedStation">
              <el-icon>
                <Promotion />
              </el-icon>
              {{ showRidingPanel ? '关闭导航' : '骑行导航' }}
            </el-button>
            <div class="radius-control">
              <span class="radius-label">搜索范围：</span>
              <el-slider v-model="searchRadius" :min="1" :max="50" :step="1" show-input :show-input-controls="false"
                style="width: 200px; margin: 0 10px;" @change="onRadiusChange" />
              <span class="radius-unit">公里</span>
            </div>
          </div>
        </div>
      </template>
      <div id="map-container" class="map-wrapper"></div>

      <!-- 地址搜索对话框 -->
      <el-dialog v-model="showLocationSearch" title="搜索地址" width="500px">
        <el-input
          v-model="searchAddress"
          placeholder="请输入地址，如：同济大学嘉定校区"
          @keyup.enter="searchAddressLocation"
          clearable
        >
          <template #append>
            <el-button @click="searchAddressLocation" :loading="searchingAddress">搜索</el-button>
          </template>
        </el-input>
        <div v-if="searchResults.length > 0" class="search-results" style="margin-top: 15px; max-height: 300px; overflow-y: auto;">
          <div
            v-for="(item, index) in searchResults"
            :key="index"
            class="search-result-item"
            @click="selectSearchResult(item)"
            style="padding: 10px; border-bottom: 1px solid #eee; cursor: pointer;"
          >
            <div style="font-weight: bold;">{{ item.name }}</div>
            <div style="color: #999; font-size: 12px;">{{ item.address }}</div>
          </div>
        </div>
      </el-dialog>

      <!-- 骑行导航面板 -->
      <div v-if="showRidingPanel" class="riding-panel">
        <div class="panel-header">
          <span>骑行导航到 {{ selectedStation?.stationName }}</span>
          <el-button type="danger" size="small" text @click="clearRidingRoute">
            <el-icon>
              <Close />
            </el-icon>
          </el-button>
        </div>
        <div id="riding-panel" class="riding-panel-content"></div>
      </div>

      <div v-if="nearbyStations.length > 0" class="station-list">
        <div class="station-list-header">
          <span>找到 {{ nearbyStations.length }} 个充电站</span>
        </div>
        <el-scrollbar height="200px">
          <div v-for="station in nearbyStations" :key="station.stationId" class="station-item"
            @click="centerToStation(station)" :class="{ 'selected': selectedStation?.stationId === station.stationId }">
            <div class="station-name">{{ station.stationName }}</div>
            <div class="station-info">
              <span class="station-address">{{ station.locationAddress }}</span>
              <div class="station-actions">
                <el-tag :type="station.status === 'operational' ? 'success' : 'warning'" size="small">
                  {{ station.status === 'operational' ? '正常' : '暂停' }}
                </el-tag>
                <el-button type="primary" size="small" text @click.stop="startRidingNavigation(station)">
                  骑行导航
                </el-button>
              </div>
            </div>
          </div>
        </el-scrollbar>
      </div>
    </el-card>
  </div>
</template>

<script>
import AMapLoader from "@amap/amap-jsapi-loader";
import { getNearbyStations } from "@/api/stations";
import { Location, Search, Promotion, Close } from "@element-plus/icons-vue";

export default {
  name: "Index",
  components: {
    Location,
    Search,
    Promotion,
    Close,
  },
  data() {
    return {
      map: null,
      AMap: null,
      userMarker: null,
      realLocationMarker: null, // 真实位置标记
      stationMarkers: [],
      currentLocation: {
        // 默认位置设为 null，等待真实定位
        // 如果定位失败，再使用这个备用位置（北京天安门）
        longitude: null,
        latitude: null,
      },
      // 备用默认位置（上海），仅在定位失败时使用
      defaultLocation: {
        longitude: 121.214041,
        latitude: 31.285733,
      },
      realLocation: null, // 真实位置
      searchRadius: 5,
      nearbyStations: [],
      loading: false,
      isFirstLoad: true,
      isMapMoving: false,
      // 地址搜索相关
      showLocationSearch: false,
      searchAddress: "",
      searchResults: [],
      searchingAddress: false,
      placeSearch: null, // 高德地图地点搜索实例
      returnToUserTimer: null,
      moveEndTimer: null, // 移动结束计时器

      // 骑行导航相关
      riding: null,
      showRidingPanel: false,
      selectedStation: null,
      ridingRoute: null,
    };
  },
  mounted() {
    this.initMap();
    // 将方法挂载到window，供信息窗口调用
    window.startRidingNavigationFromInfo = this.startRidingNavigationFromInfo.bind(this);
  },
  beforeUnmount() {
    // 清理所有定时器
    if (this.returnToUserTimer) {
      clearTimeout(this.returnToUserTimer);
      this.returnToUserTimer = null;
    }
    if (this.moveEndTimer) {
      clearTimeout(this.moveEndTimer);
      this.moveEndTimer = null;
    }
    
    // 移除地图事件监听器，防止在卸载过程中触发
    if (this.map) {
      try {
        this.map.off('movestart');
        this.map.off('mapmove');
        this.map.off('moveend');
      } catch (e) {
        // 忽略错误
      }
    }
    
    // 清理骑行导航（不调用 clearRidingRoute，避免重新添加标记）
    if (this.riding) {
      try {
        this.riding.clear();
        this.riding = null;
      } catch (e) {
        // 忽略错误
      }
    }
    
    // 清理所有标记
    if (this.map) {
      try {
        // 清理标记
        if (this.userMarker) {
          this.map.remove(this.userMarker);
          this.userMarker = null;
        }
        if (this.realLocationMarker) {
          this.map.remove(this.realLocationMarker);
          this.realLocationMarker = null;
        }
        this.stationMarkers.forEach((marker) => {
          if (marker) {
            try {
              this.map.remove(marker);
            } catch (e) {
              // 忽略错误
            }
          }
        });
        this.stationMarkers = [];
      } catch (e) {
        // 忽略错误
      }
    }
    
    // 销毁地图实例
    if (this.map) {
      try {
        this.map.destroy();
        this.map = null;
      } catch (e) {
        // 忽略错误
      }
    }
    
    // 清理状态
    this.showRidingPanel = false;
    this.selectedStation = null;
    this.ridingRoute = null;
    
    // 清理全局函数
    if (window.startRidingNavigationFromInfo) {
      window.startRidingNavigationFromInfo = null;
    }
  },
  methods: {
    // 验证定位结果是否合理
    validateLocation(position, accuracy) {
      // 检查坐标是否有效
      if (!position || !position.lng || !position.lat) {
        return { valid: false, reason: '坐标无效' };
      }

      const lng = position.lng;
      const lat = position.lat;

      // 检查坐标是否在合理范围内（中国境内大致范围）
      // 经度：73°E - 135°E，纬度：18°N - 54°N
      if (lng < 73 || lng > 135 || lat < 18 || lat > 54) {
        return { valid: false, reason: '坐标超出合理范围' };
      }

      // 检查精度，如果精度大于5000米，认为定位不准确
      if (accuracy && accuracy > 5000) {
        return { valid: false, reason: `定位精度过低（${Math.round(accuracy)}米）` };
      }

      return { valid: true };
    },

    async initMap() {
      try {
        const amapKey = process.env.VUE_APP_AMAP_KEY;
        const securityJsCode = process.env.VUE_APP_AMAP_SECURITY_JS_CODE;

        if (!amapKey) {
          this.$message.warning("高德地图key未配置，地图无法正常使用");
          return;
        }

        // 设置安全配置
        window._AMapSecurityConfig = {
          securityJsCode: securityJsCode,
        };

        this.AMap = await AMapLoader.load({
          key: amapKey,
          version: "2.0",
          plugins: [
            "AMap.Geolocation",
            "AMap.Marker",
            "AMap.InfoWindow",
            "AMap.Riding",
            "AMap.Driving",
            "AMap.Scale",
            "AMap.PlaceSearch" // 添加地点搜索插件
          ],
        });

        // 创建地图实例
        // 如果还没有定位到真实位置，先使用备用默认位置（但会立即尝试定位）
        // 注意：如果不想显示默认位置，可以将 center 设为 null，等定位成功后再设置
        const initialCenter = this.currentLocation.longitude && this.currentLocation.latitude
          ? [this.currentLocation.longitude, this.currentLocation.latitude]
          : [this.defaultLocation.longitude, this.defaultLocation.latitude];
        
        this.map = new this.AMap.Map("map-container", {
          zoom: 13,
          center: initialCenter,
        });
        
        // 如果使用的是默认位置，不显示提示，直接使用默认位置

        // 初始化骑行导航
        this.riding = new this.AMap.Riding({
          map: this.map,
          panel: "riding-panel",
          hideMarkers: false,
          isOutline: true,
          outlineColor: '#ffeeee',
          autoFitView: true
        });

        // 监听地图移动事件
        this.map.on('movestart', () => {
          this.isMapMoving = true;
        });

        this.map.on('mapmove', () => {
          if (this.map && this.userMarker && this.$el) {
            try {
              const center = this.map.getCenter();
              this.userMarker.setPosition([center.lng, center.lat]);
            } catch (e) {
              // 忽略错误，可能是在卸载过程中
            }
          }
        });

        this.map.on('moveend', () => {
          this.isMapMoving = false;
          if (this.map && this.$el) {
            try {
              const center = this.map.getCenter();
              this.currentLocation = {
                longitude: center.lng,
                latitude: center.lat,
              };
              console.log("位置已更新:", this.currentLocation);

              // 移动结束后延迟搜索，避免频繁请求
              if (this.moveEndTimer) {
                clearTimeout(this.moveEndTimer);
              }
              this.moveEndTimer = setTimeout(() => {
                // 检查组件是否还在挂载状态
                if (this.map && this.$el) {
                  this.searchNearbyStations();
                }
              }, 500);
            } catch (e) {
              // 忽略错误，可能是在卸载过程中
            }
          }
        });

        // 添加用户位置标记
        this.addUserMarker();

        // 初始化地点搜索
        this.placeSearch = new this.AMap.PlaceSearch({
          city: '上海', // 默认城市
          citylimit: false, // 不限制城市
          type: '', // 搜索所有类型
          pageSize: 10, // 每页显示10条
          pageIndex: 1,
          extensions: 'all'
        });

        // 首次加载时自动定位
        if (this.isFirstLoad) {
          this.isFirstLoad = false;
          // 只使用高德地图API定位
          this.getCurrentLocation();
        }
      } catch (error) {
        console.error("地图加载失败:", error);
        // 网络连接错误是正常的，不影响其他功能
        if (error.message && error.message.includes('ERR_CONNECTION_CLOSED')) {
          this.$message.warning("无法连接到高德地图服务器，地图功能暂时不可用。这可能是网络问题，不影响其他功能。");
        } else {
          this.$message.error("地图加载失败: " + (error.message || "未知错误"));
        }
      }
    },

    addUserMarker() {
      if (!this.map || !this.AMap) return;
      
      // 如果没有位置信息，使用默认位置
      const location = this.currentLocation.longitude && this.currentLocation.latitude
        ? this.currentLocation
        : this.defaultLocation;

      // 移除旧的用户标记
      if (this.userMarker) {
        this.map.remove(this.userMarker);
      }

      // 创建用户标记
      const userMarkerContent = document.createElement('div');
      userMarkerContent.className = 'custom-user-marker';
      userMarkerContent.innerHTML = `
        <div class="user-marker-container">
          <svg width="32" height="32" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <!-- 定位点图标 -->
            <circle cx="12" cy="12" r="8" fill="#FF4D4F" stroke="white" stroke-width="2"/>
            <circle cx="12" cy="12" r="3" fill="white"/>
            <path d="M12 2v4M12 18v4M2 12h4M18 12h4" stroke="white" stroke-width="1.5" stroke-linecap="round"/>
          </svg>
        </div>
      `;

      this.userMarker = new this.AMap.Marker({
        position: [location.longitude, location.latitude],
        content: userMarkerContent,
        offset: new this.AMap.Pixel(-16, -16),
        draggable: false,
        title: "我的位置",
        zIndex: 1000,
      });

      this.map.add(this.userMarker);

      console.log("用户位置标记已添加:", location);
    },

    // 添加真实位置标记
    addRealLocationMarker() {
      if (!this.map || !this.AMap || !this.realLocation) return;

      // 移除旧的标记
      if (this.realLocationMarker) {
        this.map.remove(this.realLocationMarker);
      }

      // 创建真实位置标记（绿色）
      const realMarkerContent = document.createElement('div');
      realMarkerContent.className = 'custom-real-location-marker';
      realMarkerContent.innerHTML = `
        <div class="real-marker-container">
          <svg width="64" height="64" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M12 2C8.13 2 5 5.13 5 9C5 14.25 12 22 12 22C12 22 19 14.25 19 9C19 5.13 15.87 2 12 2Z" fill="#52C41A" stroke="white" stroke-width="1.5"/>
            <circle cx="12" cy="9" r="3" fill="white"/>
          </svg>
        </div>
      `;

      this.realLocationMarker = new this.AMap.Marker({
        position: [this.realLocation.longitude, this.realLocation.latitude],
        content: realMarkerContent,
        offset: new this.AMap.Pixel(-12, -12),
        draggable: false,
        title: "真实位置",
        zIndex: 999,
      });

      this.map.add(this.realLocationMarker);
    },

    // 尝试使用浏览器原生定位API（快速定位）
    tryBrowserGeolocation() {
      return new Promise((resolve, reject) => {
        if (!navigator.geolocation) {
          reject(new Error('浏览器不支持定位功能'));
          return;
        }

        navigator.geolocation.getCurrentPosition(
          (position) => {
            // 浏览器定位成功，快速更新地图中心
            const lng = position.coords.longitude;
            const lat = position.coords.latitude;
            
            this.currentLocation = {
              longitude: lng,
              latitude: lat,
            };

            if (this.map) {
              this.map.setCenter([lng, lat]);
              // 根据精度调整缩放级别
              const accuracy = position.coords.accuracy || 100;
              const zoom = accuracy < 50 ? 16 : accuracy < 100 ? 15 : 14;
              this.map.setZoom(zoom);
            }

            console.log("浏览器定位成功:", {
              经度: lng,
              纬度: lat,
              精度: (position.coords.accuracy || 0) + "米",
            });

            resolve(position);
          },
          (error) => {
            console.warn("浏览器定位失败:", error.message);
            reject(error);
          },
          {
            enableHighAccuracy: true, // 要求高精度定位
            timeout: 10000, // 10秒超时
            maximumAge: 0, // 禁用缓存，强制重新定位
          }
        );
      });
    },

    getCurrentLocation() {
      if (!this.map || !this.AMap) return;

      const geolocation = new this.AMap.Geolocation({
        enableHighAccuracy: true, // 启用高精度定位（GPS）
        timeout: 15000, // 超时时间15秒
        maximumAge: 0, // 禁用缓存，强制重新定位
        convert: true, // 自动偏移坐标，偏移后的坐标为高德坐标
        showButton: false,
        buttonPosition: "LB",
        showMarker: false,
        showCircle: true,
        panToLocation: false,
        zoomToAccuracy: false,
        // 只使用高德定位，不使用浏览器原生定位
        useNative: false, // 禁用浏览器原生定位，只使用高德定位
      });

      geolocation.getCurrentPosition((status, result) => {
        // 检查组件是否还在挂载状态
        if (!this.$el || !this.map) {
          return;
        }
        
        if (status === "complete") {
          const position = result.position;
          const accuracy = result.accuracy || 0;

          // 验证定位结果
          const validation = this.validateLocation(position, accuracy);
          
          if (!validation.valid) {
            console.warn("定位结果验证失败:", validation.reason, {
              经度: position.lng,
              纬度: position.lat,
              精度: accuracy + "米",
            });
            
            // 定位结果不合理，使用默认位置（不显示提示）
            this.currentLocation = { ...this.defaultLocation };
            if (this.map && this.$el) {
              try {
                this.map.setCenter([this.currentLocation.longitude, this.currentLocation.latitude]);
                if (this.userMarker) {
                  this.userMarker.setPosition([this.currentLocation.longitude, this.currentLocation.latitude]);
                } else {
                  this.addUserMarker();
                }
                this.searchNearbyStations();
              } catch (e) {
                // 忽略错误
              }
            }
            return;
          }

          // 定位结果有效
          this.realLocation = {
            longitude: position.lng,
            latitude: position.lat,
          };

          // 更新当前位置为真实位置
          this.currentLocation = { ...this.realLocation };

          console.log("高德地图定位成功:", {
            经度: this.currentLocation.longitude,
            纬度: this.currentLocation.latitude,
            精度: accuracy + "米",
            地址: result.formattedAddress || "未知",
          });
          
          // 在控制台显示详细位置信息，方便调试
          console.log("当前位置坐标:", `经度: ${this.currentLocation.longitude}, 纬度: ${this.currentLocation.latitude}`);

          // 如果精度较大（>1000米），提示用户定位可能不准确
          let successMessage = "定位成功！";
          if (accuracy > 1000) {
            successMessage = `定位成功！但精度较低（${Math.round(accuracy)}米），位置可能不够准确。`;
          }

          try {
            // 将地图中心设置为真实位置
            this.map.setCenter([this.currentLocation.longitude, this.currentLocation.latitude]);

            // 更新用户标记位置
            if (this.userMarker) {
              this.userMarker.setPosition([this.currentLocation.longitude, this.currentLocation.latitude]);
            }

            // 添加真实位置标记
            this.addRealLocationMarker();

            // 根据精度调整缩放级别
            if (accuracy) {
              const zoom = accuracy < 50 ? 16 : accuracy < 100 ? 15 : accuracy < 500 ? 14 : 13;
              this.map.setZoom(zoom);
            }

            // 自动搜索附近充电站
            this.searchNearbyStations();

            this.$message.success(successMessage);
          } catch (e) {
            console.warn('更新地图位置时出错:', e);
          }
        } else {
          // 定位失败，使用默认位置（不显示提示）
          // 只在开发环境打印详细错误信息
          if (process.env.NODE_ENV === 'development') {
            const errorMessage = result?.message || result?.info || '定位服务暂时不可用';
            const errorType = result?.type || 'unknown';
            console.warn("定位失败:", {
              status,
              message: errorMessage,
              type: errorType,
              result: result
            });
          }
          
          // 定位失败，使用默认位置
          this.currentLocation = { ...this.defaultLocation };
          if (this.map && this.$el) {
            try {
              this.map.setCenter([this.currentLocation.longitude, this.currentLocation.latitude]);
              // 更新用户标记位置
              if (this.userMarker) {
                this.userMarker.setPosition([this.currentLocation.longitude, this.currentLocation.latitude]);
              } else {
                this.addUserMarker();
              }
              // 自动搜索附近充电站
              this.searchNearbyStations();
            } catch (e) {
              // 忽略错误
            }
          }
        }
      });
    },

    async searchNearbyStations() {
      if (!this.map) return;

      this.loading = true;
      try {
        const response = await getNearbyStations(
          this.currentLocation.latitude,
          this.currentLocation.longitude,
          this.searchRadius
        );

        if (response && response.data) {
          this.nearbyStations = response.data;
          this.addStationMarkers(this.nearbyStations);
          console.log(`以当前位置为中心搜索到 ${this.nearbyStations.length} 个充电站`);
        } else {
          this.nearbyStations = [];
          this.clearStationMarkers();
          console.log("未找到附近充电站");
        }
      } catch (error) {
        console.error("搜索附近充电站失败:", error);
        this.$message.error("搜索失败，请稍后重试");
        this.nearbyStations = [];
        this.clearStationMarkers();
      } finally {
        this.loading = false;
      }
    },

    // 搜索地址
    searchAddressLocation() {
      if (!this.placeSearch || !this.searchAddress.trim()) {
        this.$message.warning("请输入要搜索的地址");
        return;
      }

      this.searchingAddress = true;
      this.searchResults = [];

      this.placeSearch.search(this.searchAddress, (status, result) => {
        this.searchingAddress = false;
        
        if (status === 'complete' && result.poiList && result.poiList.pois) {
          this.searchResults = result.poiList.pois.map(poi => ({
            name: poi.name,
            address: poi.address,
            location: poi.location,
            lng: poi.location.lng,
            lat: poi.location.lat
          }));
          
          if (this.searchResults.length === 0) {
            this.$message.info("未找到相关地址");
          }
        } else {
          this.$message.error("搜索失败，请稍后重试");
        }
      });
    },

    // 选择搜索结果
    selectSearchResult(item) {
      if (!this.map || !this.AMap) return;

      // 更新当前位置
      this.currentLocation = {
        longitude: item.lng,
        latitude: item.lat,
      };

      // 移动地图中心
      this.map.setCenter([item.lng, item.lat]);
      this.map.setZoom(16);

      // 更新用户标记
      if (this.userMarker) {
        this.userMarker.setPosition([item.lng, item.lat]);
      } else {
        this.addUserMarker();
      }

      // 关闭搜索对话框
      this.showLocationSearch = false;
      this.searchAddress = "";
      this.searchResults = [];

      // 自动搜索附近充电站
      this.searchNearbyStations();

      this.$message.success(`已定位到：${item.name}`);
    },

    addStationMarkers(stations) {
      if (!this.map || !this.AMap) return;

      this.clearStationMarkers();

      if (!stations || stations.length === 0) {
        console.log("没有充电站数据");
        return;
      }

      console.log("开始添加充电站标记，数量:", stations.length);

      stations.forEach((station, index) => {
        if (!station.gpsCoordinates) {
          console.warn("充电站缺少坐标:", station.stationName);
          return;
        }

        const coords = station.gpsCoordinates.split(",").map(Number);
        if (coords.length !== 2 || isNaN(coords[0]) || isNaN(coords[1])) {
          console.warn("坐标格式错误:", station.gpsCoordinates);
          return;
        }

        const [lng, lat] = coords;

        console.log(`添加充电站标记 ${index + 1}:`, station.stationName, "坐标:", lng, lat);

        const infoWindow = new this.AMap.InfoWindow({
          content: `
            <div style="padding: 10px; min-width: 200px;">
              <h3 style="margin: 0 0 10px 0; font-size: 16px; font-weight: bold;">${station.stationName || "未知站点"}</h3>
              <p style="margin: 5px 0; color: #666; font-size: 14px;">
                <strong>地址：</strong>${station.locationAddress || "-"}
              </p>
              <p style="margin: 5px 0; color: #666; font-size: 14px;">
                <strong>状态：</strong>
                <span style="color: ${station.status === 'operational' ? '#67C23A' : '#E6A23C'}">
                  ${station.status === 'operational' ? '正常' : '暂停'}
                </span>
              </p>
              ${station.operationHours ? `<p style="margin: 5px 0; color: #666; font-size: 14px;"><strong>营业时间：</strong>${station.operationHours}</p>` : ''}
              ${station.contactPhone ? `<p style="margin: 5px 0; color: #666; font-size: 14px;"><strong>联系电话：</strong>${station.contactPhone}</p>` : ''}
              <div style="margin-top: 10px;">
                <button onclick="startRidingNavigationFromInfo('${station.stationId}')" 
                        style="background: #E6A23C; color: white; border: none; padding: 5px 10px; border-radius: 3px; cursor: pointer;">
                  骑行导航
                </button>
              </div>
            </div>
          `,
          offset: new this.AMap.Pixel(0, -30),
        });

        const markerContent = document.createElement('div');
        markerContent.className = 'custom-station-marker';
        markerContent.innerHTML = `
          <div class="marker-container ${station.status === 'operational' ? 'operational' : 'suspended'}">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <rect x="8" y="4" width="8" height="14" rx="1" fill="currentColor" opacity="0.9"/>
              <rect x="10" y="6" width="4" height="2" fill="white"/>
              <rect x="10" y="9" width="4" height="2" fill="white"/>
              <rect x="10" y="12" width="4" height="2" fill="white"/>
              <path d="M12 18v3M9 21h6" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
              <circle cx="12" cy="2" r="1.5" fill="currentColor"/>
            </svg>
          </div>
        `;

        const marker = new this.AMap.Marker({
          position: [lng, lat],
          content: markerContent,
          offset: new this.AMap.Pixel(-20, -20),
          title: station.stationName,
          zIndex: 100,
        });

        marker.on("click", () => {
          infoWindow.open(this.map, marker.getPosition());
        });

        this.map.add(marker);
        this.stationMarkers.push(marker);
      });

      console.log("充电站标记添加完成，共", this.stationMarkers.length, "个");

      // 调整地图视野时保持用户标记在中心
      if (this.stationMarkers.length > 0) {
        const allMarkers = this.stationMarkers.filter(Boolean);
        const bounds = this.map.getBounds();

        // 检查用户标记是否在视野内，如果不在则调整视野
        if (this.userMarker && !bounds.contains(this.userMarker.getPosition())) {
          allMarkers.push(this.userMarker);
          this.map.setFitView(allMarkers, false, [50, 50, 50, 50]);
        }
      }
    },

    clearStationMarkers() {
      if (!this.map) return;
      this.stationMarkers.forEach((marker) => {
        this.map.remove(marker);
      });
      this.stationMarkers = [];
    },

    centerToStation(station) {
      if (!this.map || !station.gpsCoordinates) return;

      const [lng, lat] = station.gpsCoordinates.split(",").map(Number);
      if (!isNaN(lng) && !isNaN(lat)) {
        this.map.setCenter([lng, lat]);
        this.map.setZoom(15);

        // 设置一个定时器，5秒后重新将地图中心设回用户位置
        if (this.returnToUserTimer) {
          clearTimeout(this.returnToUserTimer);
        }
        this.returnToUserTimer = setTimeout(() => {
          // 检查组件是否还在挂载状态
          if (this.map && this.$el) {
            try {
              this.map.setCenter([this.currentLocation.longitude, this.currentLocation.latitude]);
            } catch (e) {
              // 忽略错误
            }
          }
        }, 5000);
      }
    },

    onRadiusChange() {
      this.searchNearbyStations();
    },

    //startRidingNavigation 方法
    startRidingNavigation(station) {
      if (!this.riding || !this.realLocation) {
        this.$message.warning("请先获取当前位置");
        return;
      }
      this.selectedStation = station;
      this.showRidingPanel = true;
      const stationCoords = station.gpsCoordinates.split(",").map(Number);

      this.hideUserMarker();

      // 清除之前的路线
      this.riding.clear();
      // 使用正确的参数格式：起点坐标和终点坐标
      this.riding.search(
        [this.realLocation.longitude, this.realLocation.latitude],
        [stationCoords[0], stationCoords[1]],
        (status, result) => {
          // 检查组件是否还在挂载状态
          if (!this.$el) {
            return;
          }
          
          console.log("骑行导航状态:", status, result);
          if (status === 'complete') {
            this.$message.success('骑行路线规划完成');
            this.ridingRoute = result;
          } else {
            this.$message.error('骑行路线规划失败: ' + result);
            console.error('骑行路线规划失败:', result);
            // 如果规划失败，关闭面板
            this.showRidingPanel = false;
          }
        }
      );
    },

    // clearRidingRoute 方法，确保完全清除
    clearRidingRoute() {
      // 检查组件是否还在挂载状态，如果不在则不执行DOM操作
      if (!this.$el) {
        this.showRidingPanel = false;
        this.selectedStation = null;
        this.ridingRoute = null;
        return;
      }
      
      if (this.riding) {
        try {
          this.riding.clear();
        } catch (e) {
          console.warn('清除骑行路线时出错:', e);
        }
      }
      
      if (this.map && this.$el) {
        try {
          // 强制清除地图上的覆盖物
          this.map.clearMap();
          // 重新添加标记
          this.addUserMarker();
          this.addRealLocationMarker();
          this.addStationMarkers(this.nearbyStations);
          this.showUserMarker();
        } catch (e) {
          console.warn('清除地图覆盖物时出错:', e);
        }
      }
      
      this.showRidingPanel = false;
      this.selectedStation = null;
      this.ridingRoute = null;
    },

    // 隐藏用户位置标记
    hideUserMarker() {
      if (this.userMarker) {
        this.userMarker.hide();
      }
    },

    // 显示用户位置标记
    showUserMarker() {
      if (this.userMarker) {
        this.userMarker.show();
      }
    },

    // 供信息窗口调用的方法
    startRidingNavigationFromInfo(stationId) {
      const station = this.nearbyStations.find(s => s.stationId == stationId);
      if (station) {
        this.startRidingNavigation(station);
      } else {
        this.$message.error('未找到对应的充电站');
      }
    },

    toggleRidingPanel() {
      if (this.showRidingPanel) {
        this.clearRidingRoute();
      } else if (this.selectedStation) {
        this.startRidingNavigation(this.selectedStation);
      }
    },
  },
};
</script>

<style lang="scss" scoped>
.map-container {
  padding: 20px;
  height: calc(100vh - 100px);
  display: flex;
  flex-direction: column;

  .map-card {
    flex: 1;
    display: flex;
    flex-direction: column;
    overflow: hidden;

    :deep() {
      .el-card__body {
        flex: 1;
        display: flex;
        flex-direction: column;
        overflow: hidden;
        padding: 0;
      }
    }

    .map-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      flex-wrap: wrap;
      gap: 10px;

      .map-title {
        font-size: 18px;
        font-weight: 600;
        color: #2c3e50;
      }

      .map-controls {
        display: flex;
        align-items: center;
        flex-wrap: wrap;
        gap: 10px;

        .radius-control {
          display: flex;
          align-items: center;
          margin-left: 10px;

          .radius-label {
            font-size: 14px;
            color: #606266;
            margin-right: 5px;
          }

          .radius-unit {
            font-size: 14px;
            color: #606266;
            margin-left: 5px;
          }
        }
      }
    }

    .map-wrapper {
      flex: 1;
      width: 100%;
      min-height: 400px;
      position: relative;
    }

    // 骑行导航面板样式
    .riding-panel {
      position: absolute;
      top: 20px;
      right: 20px;
      width: 300px;
      background: white;
      border-radius: 8px;
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
      z-index: 1000;
      max-height: 400px;
      display: flex;
      flex-direction: column;

      .panel-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 12px 16px;
        border-bottom: 1px solid #ebeef5;
        background: #f5f7fa;
        border-radius: 8px 8px 0 0;

        span {
          font-weight: 600;
          color: #2c3e50;
          font-size: 14px;
        }
      }

      .riding-panel-content {
        flex: 1;
        overflow-y: auto;
        max-height: 350px;

        :deep() {
          .amap-ride-panel {
            border: none;
            border-radius: 0 0 8px 8px;

            .panel-content {
              padding: 0;
            }

            .route-list {
              max-height: 300px;
            }
          }
        }
      }
    }

    .station-list {
      border-top: 1px solid #ebeef5;
      background: #fff;

      .station-list-header {
        padding: 15px 20px;
        font-size: 16px;
        font-weight: 600;
        color: #2c3e50;
        border-bottom: 1px solid #ebeef5;
      }

      .station-item {
        padding: 15px 20px;
        border-bottom: 1px solid #f5f7fa;
        cursor: pointer;
        transition: background-color 0.3s;

        &:hover {
          background-color: #f5f7fa;
        }

        &.selected {
          background-color: #ecf5ff;
          border-left: 3px solid #409eff;
        }

        &:last-child {
          border-bottom: none;
        }

        .station-name {
          font-size: 16px;
          font-weight: 600;
          color: #2c3e50;
          margin-bottom: 8px;
        }

        .station-info {
          display: flex;
          justify-content: space-between;
          align-items: center;

          .station-address {
            font-size: 14px;
            color: #909399;
            flex: 1;
            margin-right: 10px;
          }

          .station-actions {
            display: flex;
            align-items: center;
            gap: 8px;
          }
        }
      }
    }
  }
}

/* 用户位置标记样式 */
:deep(.custom-user-marker) {
  .user-marker-container {
    width: 32px;
    height: 32px;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: default;
    filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.3));

    svg {
      width: 32px;
      height: 32px;
    }
  }
}

/* 真实位置标记样式 */
:deep(.custom-real-location-marker) {
  .real-marker-container {
    width: 24px;
    height: 24px;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: default;
    filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.3));

    svg {
      width: 24px;
      height: 24px;
    }
  }
}

/* 充电站标记样式 */
:deep(.custom-station-marker) {
  .marker-container {
    width: 40px;
    height: 40px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
    cursor: pointer;
    transition: transform 0.2s;
    border: 2px solid white;

    &:hover {
      transform: scale(1.2);
      z-index: 1000;
    }

    &.operational {
      background: linear-gradient(135deg, #67C23A 0%, #85CE61 100%);
      color: white;
    }

    &.suspended {
      background: linear-gradient(135deg, #E6A23C 0%, #EEBE77 100%);
      color: white;
    }

    svg {
      width: 24px;
      height: 24px;
    }
  }
}
</style>