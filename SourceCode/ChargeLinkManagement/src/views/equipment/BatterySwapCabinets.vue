<template>
  <div class="battery-swap-cabinets-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>换电柜管理</span>
          <div class="header-actions">
            <el-button type="primary" @click="showAddDialog">新增换电柜</el-button>
          </div>
        </div>
      </template>

      <!-- 搜索筛选区域 -->
      <div class="search-filter">
        <el-form :model="searchForm" label-width="80px">
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="站点">
                <el-select
                  v-model="searchForm.stationId"
                  placeholder="输入站点名称搜索"
                  filterable
                  remote
                  :remote-method="searchStations"
                  :loading="stationSearchLoading"
                  clearable
                  style="width: 100%"
                  @change="handleStationChange"
                >
                  <el-option
                    v-for="station in stationOptions"
                    :key="station.stationId"
                    :label="`${station.stationName} (ID: ${station.stationId})`"
                    :value="station.stationId"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="状态">
                <el-select v-model="searchForm.status" placeholder="选择状态" clearable style="width: 100%">
                  <el-option label="可用" value="available" />
                  <el-option label="暂停" value="suspended" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="24" style="text-align: right; padding-top: 32px">
              <el-button type="primary" @click="handleSearch">搜索</el-button>
              <el-button @click="resetSearch">重置</el-button>
            </el-col>
          </el-row>
        </el-form>
      </div>

      <!-- 数据表格 -->
      <el-table :data="safeCabinets" style="width: 100%" v-loading="loading">
        <el-table-column prop="deviceId" label="设备ID" width="80" />
        <el-table-column prop="deviceName" label="设备名称" width="180" show-overflow-tooltip />
        <el-table-column prop="stationName" label="所属站点" width="210">
          <template #default="scope">
            <el-button 
              type="text" 
              @click="viewStationDetail(scope?.row?.stationId)"
              :title="scope?.row?.stationName || `站点ID: ${scope?.row?.stationId}`"
              class="station-name-btn">
              {{ scope?.row?.stationName || `站点ID: ${scope?.row?.stationId}` }}
            </el-button>
          </template>
        </el-table-column>
        <el-table-column prop="totalSlots" label="总槽位数" width="120" align="center" />
        <el-table-column prop="availableSlots" label="可用槽位数" width="120" align="center" />
        <el-table-column label="使用率" width="120" align="center">
          <template #default="scope">
            <el-progress 
              :percentage="getUsagePercentage(scope?.row)" 
              :color="getUsageColor(scope?.row)"
              :stroke-width="8"
            />
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope?.row?.status)">
              {{ getStatusText(scope?.row?.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastRestockTime" label="上次电池入柜时间" width="160">
          <template #default="scope">
            {{ formatTime(scope?.row?.lastRestockTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="text" @click="viewDetail(scope?.row)">查看</el-button>
            <el-button type="text" @click="viewSlots(scope?.row)">查看槽位</el-button>
            <el-button type="text" class="danger-btn" @click="deleteCabinet(scope?.row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination v-model:current-page="currentPage" v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]" :total="totalRecords"
          layout="total, sizes, prev, pager, next, jumper" @size-change="handleSizeChange"
          @current-change="handleCurrentChange" />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="editingCabinet ? '编辑换电柜' : '新增换电柜'" width="600px">
      <el-form ref="cabinetFormRef" :model="cabinetForm" :rules="cabinetRules" label-width="120px">
        <el-form-item label="设备名称" prop="deviceName">
          <el-input v-model="cabinetForm.deviceName" placeholder="请输入设备名称" />
        </el-form-item>

        <el-form-item label="所属站点" prop="stationId">
          <el-select
            v-model="cabinetForm.stationId"
            placeholder="选择或搜索站点"
            filterable
            remote
            :remote-method="searchStations"
            :loading="stationSearchLoading"
            style="width: 100%"
          >
            <el-option
              v-for="item in stationOptions"
              :key="item.stationId"
              :label="`${item.stationName} (ID: ${item.stationId})`"
              :value="item.stationId"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="总槽位数" prop="totalSlots">
          <el-input-number v-model="cabinetForm.totalSlots" :min="1" placeholder="请输入总槽位数" />
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-select v-model="cabinetForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="可用" value="available" />
            <el-option label="暂停" value="suspended" />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveCabinet">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="换电柜详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="设备ID">{{ currentCabinet.deviceId }}</el-descriptions-item>
        <el-descriptions-item label="设备名称">{{ currentCabinet.deviceName }}</el-descriptions-item>
        <el-descriptions-item label="所属站点">
          {{ currentCabinet.stationName || `站点ID: ${currentCabinet.stationId}` }}
        </el-descriptions-item>
        <el-descriptions-item label="总槽位数">{{ currentCabinet.totalSlots }}</el-descriptions-item>
        <el-descriptions-item label="可用槽位数">{{ currentCabinet.availableSlots }}</el-descriptions-item>
        <el-descriptions-item label="使用率">
          <el-progress 
            :percentage="getUsagePercentage(currentCabinet)" 
            :color="getUsageColor(currentCabinet)"
            :stroke-width="8"
          />
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTagType(currentCabinet.status)">
            {{ getStatusText(currentCabinet.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="上次电池入柜时间">
          {{ formatTime(currentCabinet.lastRestockTime) || '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ formatTime(currentCabinet.createdTime) || '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="最后更新时间">
          {{ formatTime(currentCabinet.lastUpdated) || '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="二维码链接">
            <span v-if="currentCabinet.qrcode" class="qrcode-link" @click="showQRCode(currentCabinet.qrcode)">{{ currentCabinet.qrcode }}</span>
            <span v-else>无</span>
          </el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 站点详情对话框 -->
    <el-dialog v-model="stationDetailVisible" title="站点详情" width="640px">
      <el-descriptions :column="1" border v-loading="stationDetailLoading">
        <el-descriptions-item label="站点ID">{{ selectedStation?.stationId }}</el-descriptions-item>
        <el-descriptions-item label="站点名称">{{ selectedStation?.stationName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <span>{{ getStationStatusText(selectedStation?.status) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="站点类型">
          {{ getStationTypeText(selectedStation?.stationType) }}
        </el-descriptions-item>
        <el-descriptions-item label="地址">{{ selectedStation?.locationAddress || "-" }}</el-descriptions-item>
        <el-descriptions-item label="GPS坐标">{{ selectedStation?.gpsCoordinates || "-" }}</el-descriptions-item>
        <el-descriptions-item label="营业时间">{{ selectedStation?.operationHours || "-" }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ selectedStation?.contactPhone || "-" }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatTime(selectedStation?.createdTime) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatTime(selectedStation?.lastUpdated) }}</el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="stationDetailVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 槽位管理对话框 -->
    <el-dialog v-model="slotsDialogVisible" :title="slotsDialogTitle" width="800px">
      <div v-loading="slotsLoading">
        <div class="slots-info">
          <el-descriptions :column="3" border>
            <el-descriptions-item label="总槽位数">{{ currentCabinet.totalSlots }}</el-descriptions-item>
            <el-descriptions-item label="可用槽位数">{{ currentCabinet.availableSlots }}</el-descriptions-item>
            <el-descriptions-item label="使用率">
              <el-progress 
                :percentage="getUsagePercentage(currentCabinet)" 
                :color="getUsageColor(currentCabinet)"
                :stroke-width="8"
              />
            </el-descriptions-item>
          </el-descriptions>
        </div>
        
        <el-divider content-position="left">槽位列表</el-divider>
        
        <div class="slots-grid">
          <div
            v-for="slot in slotRows"
            :key="slot.slotId"
            class="slot-item"
          >
            <div
              class="slot-card"
              :class="getSlotCardClass(slot)"
              role="button"
              tabindex="0"
              @click="openSlotDetail(slot)"
              @keydown.enter.prevent="openSlotDetail(slot)"
            >
              <div class="slot-card-inner">
                <div class="slot-card-top">
                  <div class="slot-title">槽位 #{{ slot.slotNumber }}</div>
                  <div class="slot-status">{{ getSlotStatusText(slot.slotStatus) }}</div>
                </div>
                <div v-if="slot.slotStatus === 'occupied'" class="slot-battery-icon" aria-label="电池">
                  <!-- 简单电池图标（SVG） -->
                  <svg viewBox="0 0 64 64" width="34" height="34" focusable="false" aria-hidden="true">
                    <rect x="14" y="18" width="36" height="28" rx="6" ry="6" fill="currentColor" opacity="0.92"></rect>
                    <rect x="50" y="26" width="4" height="12" rx="2" ry="2" fill="currentColor"></rect>
                    <rect x="20" y="24" width="10" height="16" rx="3" ry="3" fill="#ffffff" opacity="0.85"></rect>
                  </svg>
                </div>
                <div v-else class="slot-empty">
                  <div class="slot-available">空槽位</div>
                </div>
              </div>
            </div>
            <div class="slot-id">ID: {{ slot.slotId }}</div>
          </div>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="slotsDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 单个槽位详情弹窗（点击槽位卡片） -->
    <el-dialog
      v-model="slotDetailDialogVisible"
      :title="slotDetailDialogTitle"
      width="760px"
      top="10vh"
      destroy-on-close
    >
      <div v-loading="slotDetailLoading">
        <el-descriptions :column="2" border>
          <el-descriptions-item
            v-for="it in slotDetailItems"
            :key="it.key"
            :label="it.label"
          >
            {{ it.value }}
          </el-descriptions-item>
        </el-descriptions>

        <template v-if="slotDetailSlot?.slotStatus === 'occupied'">
          <el-divider content-position="left">电池信息</el-divider>
          <div v-if="batteryDetailLoading" class="slot-battery-loading">电池信息加载中...</div>
          <div v-else-if="!batteryDetail || !batteryDetail.batteryId" class="slot-battery-empty">
            未获取到电池信息
          </div>
          <div v-else>
            <el-descriptions :column="2" border>
              <el-descriptions-item label="电池ID">{{ batteryDetail.batteryId }}</el-descriptions-item>
              <el-descriptions-item label="电池类型">{{ batteryDetail.batteryType }}</el-descriptions-item>
              <el-descriptions-item label="生产日期">{{ formatDate(batteryDetail.manufactureDate) }}</el-descriptions-item>
              <el-descriptions-item label="采购日期">{{ formatDate(batteryDetail.purchaseDate) }}</el-descriptions-item>
              <el-descriptions-item label="初始容量">{{ batteryDetail.initialCapacity }} Ah</el-descriptions-item>
              <el-descriptions-item label="健康度">
                <el-tag :type="getHealthTagType(batteryDetail.currentHealthPercentage)">
                  {{ batteryDetail.currentHealthPercentage }}%
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="循环次数">{{ batteryDetail.totalCycles }}</el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="getBatteryStatusTagType(batteryDetail.status)">
                  {{ getBatteryStatusText(batteryDetail.status) }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="最后维护时间">
                {{ formatTime(batteryDetail.lastMaintenanceDate) || '无' }}
              </el-descriptions-item>
              <el-descriptions-item label="最后循环更新时间">
                {{ formatTime(batteryDetail.lastCycleIncrementTime) || '无' }}
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </template>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="slotDetailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 二维码显示对话框 -->
    <el-dialog v-model="qrCodeDialogVisible" title="二维码" width="400px" center>
      <div class="qr-code-container">
        <img v-if="qrCodeUrl" :src="qrCodeUrl" alt="二维码" class="qr-code-image" />
        <div v-else class="qr-code-loading">二维码生成中...</div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  getBatterySwapCabinetsByPage,
  addSwapCabinet,
  updateSwapCabinetStatus,
  deleteSwapCabinet,
  getCabinetSlots,
  getCurrentSlotStorageRecord,
  getBatteryIdBySlotId,
  getChargingStationById,
  searchStationsForSelect
} from "@/api/stations";
import { getBatteryById } from "@/api/battery";

export default {
  name: "BatterySwapCabinets",
  data() {
    return {
      // 搜索表单
      searchForm: {
        stationId: null,
        status: ""
      },

      // 表格数据
      cabinets: [],
      loading: false,// 分页
      currentPage: 1,
      pageSize: 10,
      total: 0,
      // 二维码相关
      qrCodeDialogVisible: false,
      qrCodeUrl: "",

      // 对话框控制
      dialogVisible: false,
      detailDialogVisible: false,
      slotsDialogVisible: false,
      slotDetailDialogVisible: false,
      
      // 站点详情相关数据
      stationDetailVisible: false,
      stationDetailLoading: false,
      selectedStation: {},

      // 站点下拉框相关
      stationOptions: [],
      stationSearchLoading: false,

      // 表单数据
      editingCabinet: null,
      currentCabinet: {},
      cabinetForm: {
        deviceName: "",
        stationId: null,
        totalSlots: 0,
        availableSlots: 0,
        status: "available"
      },

      // 槽位相关
      slotsLoading: false,
      slotRows: [],
      slotsDialogTitle: "",
      slotDetailLoading: false,
      slotDetailSlot: null,
      slotDetailDialogTitle: "",
      slotDetailItems: [],
      batteryDetailLoading: false,
      batteryDetail: null,

      // 表单验证规则
      cabinetRules: {
        deviceName: [
          { required: true, message: "请输入设备名称", trigger: "blur" }
        ],
        stationId: [
          { required: true, message: "请选择站点", trigger: "change" }
        ],
        totalSlots: [
          { required: true, message: "请输入总槽位数", trigger: "blur" },
          { type: "number", min: 1, message: "总槽位数必须大于0" }
        ],
        status: [
          { required: true, message: "请选择状态", trigger: "change" }
        ]
      }
    };
  },
  computed: {
    // 确保 cabinets 始终是数组
    safeCabinets() {
      return Array.isArray(this.cabinets) ? this.cabinets : [];
    }
  },
  mounted() {
    this.fetchCabinets();
    // 初始化时加载前10个站点
    this.searchStations("");
  },
  methods: {
    // 搜索站点（用于下拉框）
    async searchStations(query) {
      this.stationSearchLoading = true;
      try {
        const response = await searchStationsForSelect(query || "");
        if (response && response.data) {
          this.stationOptions = Array.isArray(response.data) ? response.data : [];
        } else {
          this.stationOptions = [];
        }
      } catch (error) {
        console.error("搜索站点失败:", error);
        this.stationOptions = [];
      } finally {
        this.stationSearchLoading = false;
      }
    },
    
    // 站点选择变化
    handleStationChange(value) {
      // 站点选择后自动搜索
      if (value) {
        this.handleSearch();
      }
    },
    // 显示二维码
    showQRCode(qrCodeText) {
      this.qrCodeDialogVisible = true;
      this.qrCodeUrl = "";
      
      // 使用第三方API生成二维码
      // 需要对文本进行URL编码
      const encodedText = encodeURIComponent(qrCodeText);
      this.qrCodeUrl = `https://api.2dcode.biz/v1/create-qr-code?data=${encodedText}&size=256x256`;
    },
    // 获取换电柜列表
    async fetchCabinets() {
      this.loading = true;
      try {
        const response = await getBatterySwapCabinetsByPage(
          this.currentPage,
          this.pageSize,
          this.searchForm.stationId ? this.searchForm.stationId : undefined,
          this.searchForm.status || undefined
        );

        if (response && response.data) {
          const list = response.data.list;
          this.cabinets = Array.isArray(list) ? list : [];
          this.totalRecords = response.data.total || 0;
        } else {
          this.cabinets = [];
          this.totalRecords = 0;
        }
      } catch (error) {
        console.error("获取换电柜列表失败:", error);
        this.$message.error("获取换电柜列表失败");
        this.cabinets = [];
        this.totalRecords = 0;
      } finally {
        this.loading = false;
      }
    },

    // 搜索
    handleSearch() {
      this.currentPage = 1;
      this.fetchCabinets();
    },

    // 重置搜索
    resetSearch() {
      this.searchForm = {
        stationId: null,
        status: ""
      };
      this.currentPage = 1;
      this.fetchCabinets();
    },

    // 分页处理
    handleSizeChange(val) {
      this.pageSize = val;
      this.currentPage = 1;
      this.fetchCabinets();
    },

    handleCurrentChange(val) {
      this.currentPage = val;
      this.fetchCabinets();
    },

    // 状态显示
    getStatusText(status) {
      const statusMap = {
        'available': '可用',
        'suspended': '暂停'
      };
      return statusMap[status] || status;
    },

    getStatusTagType(status) {
      const types = {
        'available': 'success',
        'suspended': 'warning'
      };
      return types[status] || 'info';
    },

    // 计算使用率
    getUsagePercentage(cabinet) {
      if (!cabinet || cabinet.totalSlots === 0) return 0;
      return Math.round(((cabinet.totalSlots - cabinet.availableSlots) / cabinet.totalSlots) * 100);
    },

    // 获取使用率颜色
    getUsageColor(cabinet) {
      const percentage = this.getUsagePercentage(cabinet);
      if (percentage < 60) return '#67c23a'; // 绿色
      if (percentage < 80) return '#e6a23c'; // 橙色
      return '#f56c6c'; // 红色
    },

    // 时间格式化
    formatTime(time) {
      if (!time) return "-";
      return new Date(time).toLocaleString();
    },

    formatDate(date) {
      if (!date) return "-";
      return new Date(date).toLocaleDateString();
    },

    // 显示新增对话框
    showAddDialog() {
      this.editingCabinet = null;
      this.cabinetForm = {
        deviceName: "",
        stationId: null,
        totalSlots: 0,
        availableSlots: 0,
        status: "available"
      };
      this.dialogVisible = true;
    },

    // 查看详情
    viewDetail(row) {
      this.currentCabinet = row;
      this.detailDialogVisible = true;
    },

    // 查看槽位
    async viewSlots(cabinet) {
      this.currentCabinet = cabinet;
      this.slotsDialogTitle = `换电柜槽位 - ${cabinet.deviceName} (#${cabinet.deviceId})`;
      this.slotsDialogVisible = true;
      this.slotsLoading = true;
      try {
        const res = await getCabinetSlots(cabinet.deviceId);
        this.slotRows = res?.data || [];
      } catch (e) {
        this.slotRows = [];
      } finally {
        this.slotsLoading = false;
      }
    },

    // 槽位卡片样式
    getSlotCardClass(slot) {
      return {
        "is-available": slot.slotStatus === "available",
        "is-occupied": slot.slotStatus === "occupied",
        "is-error": slot.slotStatus === "error",
      };
    },

    // 槽位状态文本
    getSlotStatusText(status) {
      const statusMap = {
        'available': '可用',
        'occupied': '占用',
        'error': '故障'
      };
      return statusMap[status] || status;
    },

    // 打开槽位详情
    async openSlotDetail(slot) {
      this.slotDetailDialogTitle = `槽位详情 - #${slot.slotNumber}`;
      this.slotDetailDialogVisible = true;
      this.slotDetailLoading = true;
      this.slotDetailSlot = slot;
      this.batteryDetail = null;
      
      try {
        // 构建槽位详情项
        this.slotDetailItems = [
          { key: "slotId", label: "槽位ID", value: slot.slotId },
          { key: "slotNumber", label: "槽位编号", value: slot.slotNumber },
          { key: "slotStatus", label: "槽位状态", value: this.getSlotStatusText(slot.slotStatus) },
          { key: "batteryId", label: "电池ID", value: slot.slotStatus === 'occupied' ? "加载中..." : "-" },
        ];
        
        // 如果槽位状态为占用，获取电池ID
        if (slot.slotStatus === 'occupied') {
          try {
            const batteryIdRes = await getBatteryIdBySlotId(slot.slotId);
            const batteryId = batteryIdRes?.data;
            
            // 更新电池ID显示
            this.slotDetailItems = this.slotDetailItems.map(item => 
              item.key === "batteryId" 
                ? { ...item, value: batteryId && batteryId !== -1 ? batteryId : "-" }
                : item
            );
            
            // 如果获取到有效电池ID，获取电池详情
            if (batteryId && batteryId !== -1) {
              this.batteryDetailLoading = true;
              try {
                const batteryRes = await getBatteryById(batteryId);
                this.batteryDetail = batteryRes?.data || null;
              } catch (e) {
                this.batteryDetail = null;
              } finally {
                this.batteryDetailLoading = false;
              }
            }
          } catch (e) {
            // 获取电池ID失败
            this.slotDetailItems = this.slotDetailItems.map(item => 
              item.key === "batteryId" 
                ? { ...item, value: "获取失败" }
                : item
            );
          }
        }
      } catch (e) {
        this.slotDetailItems = [];
      } finally {
        this.slotDetailLoading = false;
      }
    },

    // 健康度标签类型
    getHealthTagType(percentage) {
      if (percentage >= 80) return "success";
      if (percentage >= 60) return "warning";
      return "danger";
    },

    // 电池状态标签类型
    getBatteryStatusTagType(status) {
      const statusMap = {
        available: "success",
        in_use: "primary",
        maintenance: "warning",
        retired: "danger",
      };
      return statusMap[status] || "info";
    },

    // 电池状态文本
    getBatteryStatusText(status) {
      const statusMap = {
        available: "可用",
        in_use: "使用中",
        maintenance: "维护中",
        retired: "已退役",
      };
      return statusMap[status] || status;
    },

    // 保存换电柜
    async saveCabinet() {
      this.$refs.cabinetFormRef.validate(async (valid) => {
        if (valid) {
          try {
            const now = new Date().toISOString();
            const payload = {
              ...this.cabinetForm,
              availableSlots: this.cabinetForm.totalSlots, // 新增时可用槽位等于总槽位
              lastRestockTime: now, // 默认使用当前时间
              createdTime: now,
              lastUpdated: now
            };

            if (this.editingCabinet) {
              // 编辑模式
              await updateSwapCabinetStatus(this.editingCabinet.deviceId, payload.status);
              this.$message.success("更新成功");
            } else {
              // 新增模式
              await addSwapCabinet(payload);
              this.$message.success("添加成功");
            }

            this.dialogVisible = false;
            this.fetchCabinets();
          } catch (error) {
            console.error("保存换电柜失败:", error);
            this.$message.error("保存失败");
          }
        }
      });
    },

    // 删除换电柜
    async deleteCabinet(row) {
      this.$confirm(`确定要删除换电柜 "${row.deviceName}" 吗？`, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(async () => {
        try {
          await deleteSwapCabinet(row.deviceId);
          this.$message.success("删除成功");
          this.fetchCabinets();
        } catch (error) {
          console.error("删除换电柜失败:", error);
          this.$message.error("删除失败");
        }
      }).catch(() => {
        // 用户取消删除
      });
    },

    // 查看站点详情
    async viewStationDetail(stationId) {
      if (!stationId) {
        this.$message.warning("站点ID不存在");
        return;
      }

      this.stationDetailVisible = true;
      this.stationDetailLoading = true;
      
      try {
        const response = await getChargingStationById(stationId);
        if (response && response.data) {
          this.selectedStation = response.data;
        } else {
          this.selectedStation = {};
          this.$message.warning("未找到站点信息");
        }
      } catch (error) {
        console.error("获取站点详情失败:", error);
        this.$message.error("获取站点详情失败");
        this.selectedStation = {};
      } finally {
        this.stationDetailLoading = false;
      }
    },

    // 站点状态显示
    getStationStatusText(status) {
      const statusMap = {
        'active': '运营中',
        'inactive': '已停用',
        'maintenance': '维护中'
      };
      return statusMap[status] || status;
    },

    // 站点类型显示
    getStationTypeText(type) {
      const typeMap = {
        'public': '公共站',
        'private': '私人站',
        'enterprise': '企业站'
      };
      return typeMap[type] || type;
    }
  }
};
</script>

<style lang="scss" scoped>
.battery-swap-cabinets-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.search-filter {
  margin-bottom: 20px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }
  
  .qrcode-link {
    color: var(--el-color-primary);
    cursor: pointer;
    text-decoration: underline;
  }
  
  .qr-code-container {
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 20px;
  }
  
  .qr-code-image {
    max-width: 100%;
    height: auto;
  }
  
  .qr-code-loading {
    padding: 50px 0;
    text-align: center;
    color: var(--el-text-color-secondary);
  }


.danger-btn {
  color: #f56c6c;
}

.danger-btn:hover {
  color: #f78989;
}

.slots-info {
  margin-bottom: 20px;
}

.slots-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 16px;
}

.slot-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.slot-card {
  width: 100%;
  border-radius: 8px;
  border: 1px solid #dcdfe6;
  cursor: pointer;
  transition: all 0.3s;
  overflow: hidden;
  
  &:hover {
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
    transform: translateY(-2px);
  }
  
  &.is-available {
    border-color: #67c23a;
    background-color: rgba(103, 194, 58, 0.05);
  }
  
  &.is-occupied {
    border-color: #409eff;
    background-color: rgba(64, 158, 255, 0.05);
  }
  
  &.is-error {
    border-color: #f56c6c;
    background-color: rgba(245, 108, 108, 0.05);
  }
}

.slot-card-inner {
  padding: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.slot-card-top {
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.slot-title {
  font-weight: bold;
  font-size: 14px;
}

.slot-status {
  font-size: 12px;
  color: #909399;
}

.slot-battery-icon {
  color: #409eff;
  margin-top: 4px;
  height: 34px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.slot-empty {
  height: 34px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 4px;
}

.slot-available {
  font-size: 14px;
  color: #909399;
}

.slot-id {
  margin-top: 4px;
  font-size: 12px;
  color: #909399;
}

.slot-battery-loading,
.slot-battery-empty {
  padding: 20px;
  text-align: center;
  color: #909399;
}

.station-name-btn {
  color: #f56c6c;
  font-weight: bold;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  display: inline-block;
}
</style>