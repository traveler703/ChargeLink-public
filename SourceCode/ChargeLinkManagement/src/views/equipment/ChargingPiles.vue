<template>
  <div class="charging-piles-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>充电桩管理</span>
          <div class="header-actions">
            <el-button type="primary" @click="showAddDialog">新增充电桩</el-button>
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
      <el-table :data="safeChargingPiles" style="width: 100%" v-loading="loading">
        <el-table-column prop="deviceId" label="设备ID" width="80" />
        <el-table-column prop="deviceName" label="设备名称" width="100" show-overflow-tooltip />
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
        <el-table-column prop="pileType" label="充电桩类型" width="120">
          <template #default="scope">
            {{ getPileTypeText(scope?.row?.pileType) }}
          </template>
        </el-table-column>
        <el-table-column prop="powerLevel" label="额定电压(V)" width="120" align="center" />
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope?.row?.status)">
              {{ getStatusText(scope?.row?.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cumulativeUsageHours" label="累计使用时长(h)" width="140" align="center" />
        <el-table-column prop="currentChargingKw" label="额定功率(kW)" width="140" align="center" />
        <el-table-column prop="lastMaintenanceDate" label="上次维护时间" width="160">
          <template #default="scope">
            {{ formatTime(scope?.row?.lastMaintenanceDate) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button type="text" @click="viewDetail(scope?.row)">查看</el-button>
            <el-button type="text" class="danger-btn" @click="deleteChargingPile(scope?.row)">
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
    <el-dialog v-model="dialogVisible" :title="editingPile ? '编辑充电桩' : '新增充电桩'" width="600px">
      <el-form ref="pileFormRef" :model="pileForm" :rules="pileRules" label-width="120px">
        <el-form-item label="设备名称" prop="deviceName">
          <el-input v-model="pileForm.deviceName" placeholder="请输入设备名称" />
        </el-form-item>

        <el-form-item label="所属站点" prop="stationId">
          <el-select
            v-model="pileForm.stationId"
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

        <el-form-item label="充电桩类型" prop="pileType">
          <el-select v-model="pileForm.pileType" placeholder="请选择充电桩类型" style="width: 100%">
            <el-option label="快充" value="fast_charging" />
            <el-option label="慢充" value="slow_charging" />
          </el-select>
        </el-form-item>

        <el-form-item label="额定电压(V)" prop="powerLevel">
          <el-input v-model.number="pileForm.powerLevel" type="number" placeholder="请输入额定电压" />
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-select v-model="pileForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="可用" value="available" />
            <el-option label="暂停" value="suspended" />
          </el-select>
        </el-form-item>

        <el-form-item label="额定功率(kW)" prop="currentChargingKw">
          <el-input v-model.number="pileForm.currentChargingKw" type="number" placeholder="请输入额定功率" />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="savePile">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="充电桩详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="设备ID">{{ currentPile.deviceId }}</el-descriptions-item>
        <el-descriptions-item label="设备名称">{{ currentPile.deviceName }}</el-descriptions-item>
        <el-descriptions-item label="所属站点">
          {{ currentPile.stationName || `站点ID: ${currentPile.stationId}` }}
        </el-descriptions-item>
        <el-descriptions-item label="充电桩类型">{{ getPileTypeText(currentPile.pileType) }}</el-descriptions-item>
        <el-descriptions-item label="额定电压">{{ currentPile.powerLevel }} V</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTagType(currentPile.status)">
            {{ getStatusText(currentPile.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="累计使用时长">{{ currentPile.cumulativeUsageHours }} h</el-descriptions-item>
        <el-descriptions-item label="额定功率">{{ currentPile.currentChargingKw }} kW</el-descriptions-item>
        <el-descriptions-item label="上次维护时间">
          {{ formatTime(currentPile.lastMaintenanceDate) || '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ formatTime(currentPile.createdTime) || '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="最后更新时间">
          {{ formatTime(currentPile.lastUpdated) || '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="二维码链接">
            <span v-if="currentPile.qrcode" class="qrcode-link" @click="showQRCode(currentPile.qrcode)">{{ currentPile.qrcode }}</span>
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
  getChargingPilesByPage,
  addChargingPile,
  updateChargingPileStatus,
  deleteChargingPile,
  getChargingStationById,
  searchChargingStationsForSelect
} from "@/api/stations";

export default {
  name: "ChargingPiles",
  data() {
    return {
      // 搜索表单
      searchForm: {
        stationId: null,
        status: ""
      },

      // 表格数据
      chargingPiles: [],
      loading: false,// 分页
      currentPage: 1,
      pageSize: 10,
      totalRecords: 0,
      // 二维码相关
      qrCodeDialogVisible: false,
      qrCodeUrl: "",

      // 对话框控制
      dialogVisible: false,
      detailDialogVisible: false,

      // 表单数据
      editingPile: null,
      currentPile: {},
      pileForm: {
        deviceName: "",
        stationId: null,
        pileType: "fast_charging",
        powerLevel: 0,
        status: "available",
        currentChargingKw: 0
      },

      // 表单验证规则
      pileRules: {
        deviceName: [
          { required: true, message: "请输入设备名称", trigger: "blur" }
        ],
        stationId: [
          { required: true, message: "请选择站点", trigger: "change" }
        ],
        pileType: [
          { required: true, message: "请选择充电桩类型", trigger: "change" }
        ],
        powerLevel: [
          { required: true, message: "请输入额定电压", trigger: "blur" },
          { type: "number", message: "额定电压必须为数字" }
        ],
        status: [
          { required: true, message: "请选择状态", trigger: "change" }
        ],
        currentChargingKw: [
          { type: "number", message: "额定功率必须为数字" }
        ]
      },

      // 站点详情相关数据
      stationDetailVisible: false,
      stationDetailLoading: false,
      selectedStation: {},
      
      // 站点下拉框相关
      stationOptions: [],
      stationSearchLoading: false
    };
  },
  mounted() {
    this.fetchChargingPiles();
    // 初始化时加载前10个站点
    this.searchStations("");
  },
  computed: {
    // 确保 chargingPiles 始终是数组
    safeChargingPiles() {
      return Array.isArray(this.chargingPiles) ? this.chargingPiles : [];
    }
  },
  methods: {
    // 搜索站点（用于下拉框）
    async searchStations(query) {
      this.stationSearchLoading = true;
      try {
        const response = await searchChargingStationsForSelect(query || "", 10);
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
    // 获取充电桩列表
    async fetchChargingPiles() {
      this.loading = true;
      try {
        const response = await getChargingPilesByPage(
          this.currentPage,
          this.pageSize,
          this.searchForm.stationId ? this.searchForm.stationId : undefined,
          this.searchForm.status || undefined
        );

        if (response && response.data) {
          const list = response.data.list;
          this.chargingPiles = Array.isArray(list) ? list : [];
          this.totalRecords = response.data.total || 0;
        } else {
          this.chargingPiles = [];
          this.totalRecords = 0;
        }
      } catch (error) {
        console.error("获取充电桩列表失败:", error);
        this.$message.error("获取充电桩列表失败");
        this.chargingPiles = [];
        this.totalRecords = 0;
      } finally {
        this.loading = false;
      }
    },

    // 搜索
    handleSearch() {
      this.currentPage = 1;
      this.fetchChargingPiles();
    },

    // 重置搜索
    resetSearch() {
      this.searchForm = {
        stationId: null,
        status: ""
      };
      this.currentPage = 1;
      this.fetchChargingPiles();
    },

    // 分页处理
    handleSizeChange(val) {
      this.pageSize = val;
      this.currentPage = 1;
      this.fetchChargingPiles();
    },

    handleCurrentChange(val) {
      this.currentPage = val;
      this.fetchChargingPiles();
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

    // 充电桩类型显示
    getPileTypeText(pileType) {
      const typeMap = {
        'fast_charging': '快充',
        'slow_charging': '慢充'
      };
      return typeMap[pileType] || pileType;
    },

    // 时间格式化
    formatTime(time) {
      if (!time) return "-";
      return new Date(time).toLocaleString();
    },

    // 显示新增对话框
    showAddDialog() {
      this.editingPile = null;
      this.pileForm = {
        deviceName: "",
        stationId: null,
        pileType: "fast_charging",
        powerLevel: 0,
        status: "available",
        currentChargingKw: 0
      };
      this.dialogVisible = true;
    },

    // 查看详情
    viewDetail(row) {
      this.currentPile = row;
      this.detailDialogVisible = true;
    },

    // 保存充电桩
    async savePile() {
      this.$refs.pileFormRef.validate(async (valid) => {
        if (valid) {
          try {
            const now = new Date().toISOString();
            const payload = {
              ...this.pileForm,
              cumulativeUsageHours: 0, // 默认值为0
              createdTime: now,
              lastUpdated: now
            };

            if (this.editingPile) {
              // 编辑模式
              await updateChargingPileStatus(this.editingPile.deviceId, payload.status);
              this.$message.success("更新成功");
            } else {
              // 新增模式
              await addChargingPile(payload);
              this.$message.success("添加成功");
            }

            this.dialogVisible = false;
            this.fetchChargingPiles();
          } catch (error) {
            console.error("保存充电桩失败:", error);
            this.$message.error("保存失败");
          }
        }
      });
    },

    // 删除充电桩
    async deleteChargingPile(row) {
      this.$confirm(`确定要删除充电桩 "${row.deviceName}" 吗？`, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(async () => {
        try {
          await deleteChargingPile(row.deviceId);
          this.$message.success("删除成功");
          this.fetchChargingPiles();
        } catch (error) {
          console.error("删除充电桩失败:", error);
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
.charging-piles-container {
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