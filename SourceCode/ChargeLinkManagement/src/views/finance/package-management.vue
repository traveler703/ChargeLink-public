<template>
  <div class="package-management-container">
    <!-- 顶部标题和操作栏 -->
    <div class="header-section">
      <h2 class="page-title">套餐管理</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        新增{{ activeTab === 'charging' ? '充电' : '换电' }}套餐
      </el-button>
    </div>

    <!-- 标签页 -->
    <el-card class="tabs-card">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="充电套餐" name="charging">
          <!-- 搜索栏 -->
          <el-card class="search-card">
            <el-form :inline="true" :model="chargingSearchForm" class="search-form">
              <el-form-item label="套餐名称">
                <el-input
                  v-model="chargingSearchForm.packageName"
                  placeholder="请输入套餐名称"
                  clearable
                  style="width: 200px"
                />
              </el-form-item>
              <el-form-item label="状态">
                <el-select
                  v-model="chargingSearchForm.status"
                  placeholder="请选择状态"
                  clearable
                  style="width: 150px"
                >
                  <el-option label="全部" value="" />
                  <el-option label="启用" value="1" />
                  <el-option label="禁用" value="0" />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleSearch('charging')">
                  <el-icon><Search /></el-icon>
                  查询
                </el-button>
                <el-button @click="handleReset('charging')">
                  <el-icon><Refresh /></el-icon>
                  重置
                </el-button>
              </el-form-item>
            </el-form>
          </el-card>

          <!-- 套餐列表 -->
          <el-card class="table-card">
            <el-table
              v-loading="chargingLoading"
              :data="chargingPackageList"
              border
              stripe
              style="width: 100%"
            >
              <el-table-column type="index" label="序号" width="60" align="center" />
              <el-table-column prop="packageName" label="套餐名称" min-width="150" />
              <el-table-column prop="price" label="价格(元)" width="120" align="center">
                <template #default="{ row }">
                  <span class="price-text">¥{{ row.price }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="duration" label="时长(天)" width="120" align="center">
                <template #default="{ row }">
                  {{ row.duration }}天
                </template>
              </el-table-column>
              <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
              <el-table-column prop="status" label="状态" width="100" align="center">
                <template #default="{ row }">
                  <el-switch
                    v-model="row.status"
                    :active-value="1"
                    :inactive-value="0"
                    @change="handleStatusChange(row, 'charging')"
                  />
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="创建时间" width="180" align="center">
                <template #default="{ row }">
                  {{ formatDateTime(row.createTime) }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200" align="center" fixed="right">
                <template #default="{ row }">
                  <el-button type="primary" link size="small" @click="handleEdit(row, 'charging')">
                    <el-icon><Edit /></el-icon>
                    编辑
                  </el-button>
                  <el-button type="danger" link size="small" @click="handleDelete(row, 'charging')">
                    <el-icon><Delete /></el-icon>
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>

            <!-- 分页 -->
            <div class="pagination-container">
              <el-pagination
                v-model:current-page="chargingPagination.page"
                v-model:page-size="chargingPagination.size"
                :total="chargingPagination.total"
                :page-sizes="[10, 20, 50, 100]"
                layout="total, sizes, prev, pager, next, jumper"
                @size-change="handleSizeChange('charging', $event)"
                @current-change="handlePageChange('charging', $event)"
              />
            </div>
          </el-card>
        </el-tab-pane>

        <el-tab-pane label="换电套餐" name="swap">
          <!-- 搜索栏 -->
          <el-card class="search-card">
            <el-form :inline="true" :model="swapSearchForm" class="search-form">
              <el-form-item label="套餐名称">
                <el-input
                  v-model="swapSearchForm.packageName"
                  placeholder="请输入套餐名称"
                  clearable
                  style="width: 200px"
                />
              </el-form-item>
              <el-form-item label="状态">
                <el-select
                  v-model="swapSearchForm.status"
                  placeholder="请选择状态"
                  clearable
                  style="width: 150px"
                >
                  <el-option label="全部" value="" />
                  <el-option label="启用" value="1" />
                  <el-option label="禁用" value="0" />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleSearch('swap')">
                  <el-icon><Search /></el-icon>
                  查询
                </el-button>
                <el-button @click="handleReset('swap')">
                  <el-icon><Refresh /></el-icon>
                  重置
                </el-button>
              </el-form-item>
            </el-form>
          </el-card>

          <!-- 套餐列表 -->
          <el-card class="table-card">
            <el-table
              v-loading="swapLoading"
              :data="swapPackageList"
              border
              stripe
              style="width: 100%"
            >
              <el-table-column type="index" label="序号" width="60" align="center" />
              <el-table-column prop="packageName" label="套餐名称" min-width="150" />
              <el-table-column prop="price" label="价格(元)" width="120" align="center">
                <template #default="{ row }">
                  <span class="price-text">¥{{ row.price }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="duration" label="时长(天)" width="120" align="center">
                <template #default="{ row }">
                  {{ row.duration }}天
                </template>
              </el-table-column>
              <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
              <el-table-column prop="status" label="状态" width="100" align="center">
                <template #default="{ row }">
                  <el-switch
                    v-model="row.status"
                    :active-value="1"
                    :inactive-value="0"
                    @change="handleStatusChange(row, 'swap')"
                  />
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="创建时间" width="180" align="center">
                <template #default="{ row }">
                  {{ formatDateTime(row.createTime) }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200" align="center" fixed="right">
                <template #default="{ row }">
                  <el-button type="primary" link size="small" @click="handleEdit(row, 'swap')">
                    <el-icon><Edit /></el-icon>
                    编辑
                  </el-button>
                  <el-button type="danger" link size="small" @click="handleDelete(row, 'swap')">
                    <el-icon><Delete /></el-icon>
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>

            <!-- 分页 -->
            <div class="pagination-container">
              <el-pagination
                v-model:current-page="swapPagination.page"
                v-model:page-size="swapPagination.size"
                :total="swapPagination.total"
                :page-sizes="[10, 20, 50, 100]"
                layout="total, sizes, prev, pager, next, jumper"
                @size-change="handleSizeChange('swap', $event)"
                @current-change="handlePageChange('swap', $event)"
              />
            </div>
          </el-card>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="套餐名称" prop="packageName">
          <el-input v-model="formData.packageName" placeholder="请输入套餐名称" />
        </el-form-item>
        <el-form-item label="价格(元)" prop="price">
          <el-input-number
            v-model="formData.price"
            :min="0"
            :precision="2"
            :step="0.1"
            controls-position="right"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="时长(天)" prop="duration">
          <el-input-number
            v-model="formData.duration"
            :min="1"
            controls-position="right"
            style="width: 200px"
          />
          <span style="margin-left: 10px; color: #909399">天</span>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入套餐描述"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { Plus, Search, Refresh, Edit, Delete } from "@element-plus/icons-vue";
import { ElMessage, ElMessageBox } from "element-plus";
import dayjs from "dayjs";
import { mapGetters } from "vuex";
import {
  getChargePlanList,
  getChargePlanDetail,
  createChargePlan,
  updateChargePlan,
  deleteChargePlan,
} from "@/api/chargePlan";
import {
  getBatteryPlanList,
  getBatteryPlanDetail,
  createBatteryPlan,
  updateBatteryPlan,
  deleteBatteryPlan,
} from "@/api/batteryPlan";

export default {
  name: "PackageManagement",
  components: {
    Plus,
    Search,
    Refresh,
    Edit,
    Delete,
  },
  computed: {
    ...mapGetters({
      adminId: "user/adminId",
    }),
  },
  data() {
    return {
      activeTab: "charging",
      chargingLoading: false,
      swapLoading: false,
      chargingSearchForm: {
        packageName: "",
        status: "",
      },
      swapSearchForm: {
        packageName: "",
        status: "",
      },
      chargingPackageList: [],
      swapPackageList: [],
      chargingPagination: {
        page: 1,
        size: 10,
        total: 0,
      },
      swapPagination: {
        page: 1,
        size: 10,
        total: 0,
      },
      dialogVisible: false,
      dialogTitle: "新增套餐",
      formData: {
        packageId: null,
        packageName: "",
        packageType: "charging",
        price: 0,
        duration: 1,
        durationUnit: "day",
        description: "",
        status: 1,
        batteryTypeId: null, // 换电套餐专用：电池类型ID
        maxSwaps: null, // 换电套餐专用：最大换电次数
      },
      formRules: {
        packageName: [
          { required: true, message: "请输入套餐名称", trigger: "blur" },
        ],
        price: [
          { required: true, message: "请输入价格", trigger: "blur" },
          { type: "number", min: 0, message: "价格不能小于0", trigger: "blur" },
        ],
        duration: [
          { required: true, message: "请输入时长", trigger: "blur" },
          { type: "number", min: 1, message: "时长必须大于0", trigger: "blur" },
        ],
      },
    };
  },
  mounted() {
    this.fetchPackageList("charging");
    this.fetchPackageList("swap");
  },
  methods: {
    // 标签页切换
    handleTabChange(tabName) {
      // 切换标签页时，如果该标签页还没有数据，则加载数据
      if (tabName === "charging" && this.chargingPackageList.length === 0) {
        this.fetchPackageList("charging");
      } else if (tabName === "swap" && this.swapPackageList.length === 0) {
        this.fetchPackageList("swap");
      }
    },
    // 数据格式转换：后端 -> 前端（充电套餐）
    convertChargeBackendToFrontend(backendData) {
      return {
        packageId: backendData.planId,
        packageName: backendData.planName,
        packageType: "charging",
        price: backendData.price,
        duration: backendData.durationDays,
        durationUnit: "day",
        description: backendData.description || "",
        status: backendData.status === "ACTIVE" ? 1 : 0,
        createTime: backendData.createdTime || backendData.updatedTime,
      };
    },
    // 数据格式转换：后端 -> 前端（换电套餐）
    convertBatteryBackendToFrontend(backendData) {
      return {
        packageId: backendData.planId,
        packageName: backendData.planName,
        packageType: "swap",
        price: backendData.price,
        duration: backendData.durationDays,
        durationUnit: "day",
        description: backendData.description || "",
        status: backendData.status === "active" ? 1 : 0,
        createTime: backendData.createdTime || backendData.updatedTime,
        batteryTypeId: backendData.batteryTypeId || null,
        maxSwaps: backendData.maxSwaps || null,
      };
    },
    // 数据格式转换：前端 -> 后端（充电套餐）
    convertChargeFrontendToBackend(frontendData) {
      return {
        planName: frontendData.packageName,
        description: frontendData.description || "",
        price: frontendData.price,
        durationDays: frontendData.duration,
        status: frontendData.status === 1 ? "ACTIVE" : "INACTIVE",
      };
    },
    // 数据格式转换：前端 -> 后端（换电套餐）
    convertBatteryFrontendToBackend(frontendData) {
      return {
        planName: frontendData.packageName,
        batteryTypeId: frontendData.batteryTypeId || null,
        description: frontendData.description || "",
        price: frontendData.price,
        durationDays: frontendData.duration,
        maxSwaps: frontendData.maxSwaps || null,
        status: frontendData.status === 1 ? "active" : "inactive",
      };
    },
    // 获取套餐列表
    async fetchPackageList(type) {
      const loadingKey = type === "charging" ? "chargingLoading" : "swapLoading";
      const searchForm = type === "charging" ? this.chargingSearchForm : this.swapSearchForm;
      const pagination = type === "charging" ? this.chargingPagination : this.swapPagination;
      
      this[loadingKey] = true;
      try {
        if (type === "charging") {
          // 调用充电套餐API
          const params = {
            planName: searchForm.packageName || undefined,
            status: searchForm.status ? (searchForm.status === "1" ? "ACTIVE" : "INACTIVE") : undefined,
            pageNum: pagination.page,
            pageSize: pagination.size,
          };
          
          const response = await getChargePlanList(params);
          
          if (response.code === 200 && response.data) {
            // 转换数据格式
            this.chargingPackageList = (response.data.list || []).map((item) =>
              this.convertChargeBackendToFrontend(item)
            );
            this.chargingPagination.total = response.data.total || 0;
          } else {
            ElMessage.error(response.msg || "获取充电套餐列表失败");
          }
        } else {
          // 调用换电套餐API
          const params = {
            planName: searchForm.packageName || undefined,
            status: searchForm.status ? (searchForm.status === "1" ? "active" : "inactive") : undefined,
            pageNum: pagination.page,
            pageSize: pagination.size,
          };
          
          const response = await getBatteryPlanList(params);
          
          if (response.code === 200 && response.data) {
            // 转换数据格式
            this.swapPackageList = (response.data.list || []).map((item) =>
              this.convertBatteryBackendToFrontend(item)
            );
            this.swapPagination.total = response.data.total || 0;
          } else {
            ElMessage.error(response.msg || "获取换电套餐列表失败");
          }
        }
      } catch (error) {
        ElMessage.error(`获取${type === "charging" ? "充电" : "换电"}套餐列表失败`);
        console.error(error);
      } finally {
        this[loadingKey] = false;
      }
    },
    // 搜索
    handleSearch(type) {
      if (type === "charging") {
        this.chargingPagination.page = 1;
      } else {
        this.swapPagination.page = 1;
      }
      this.fetchPackageList(type);
    },
    // 重置
    handleReset(type) {
      if (type === "charging") {
        this.chargingSearchForm = {
          packageName: "",
          status: "",
        };
        this.chargingPagination.page = 1;
      } else {
        this.swapSearchForm = {
          packageName: "",
          status: "",
        };
        this.swapPagination.page = 1;
      }
      this.fetchPackageList(type);
    },
    // 新增
    handleAdd() {
      this.dialogTitle = `新增${this.activeTab === "charging" ? "充电" : "换电"}套餐`;
      this.formData = {
        packageId: null,
        packageName: "",
        packageType: this.activeTab,
        price: 0,
        duration: 1,
        durationUnit: "day",
        description: "",
        status: 1,
        batteryTypeId: null, // 换电套餐专用
        maxSwaps: null, // 换电套餐专用
      };
      this.dialogVisible = true;
    },
    // 编辑
    async handleEdit(row, type) {
      if (type === "charging") {
        try {
          // 获取详情
          const response = await getChargePlanDetail(row.packageId);
          if (response.code === 200 && response.data) {
            this.dialogTitle = "编辑充电套餐";
            this.formData = this.convertChargeBackendToFrontend(response.data);
            this.dialogVisible = true;
          } else {
            ElMessage.error(response.msg || "获取套餐详情失败");
          }
        } catch (error) {
          ElMessage.error("获取套餐详情失败");
          console.error(error);
        }
      } else {
        try {
          // 获取换电套餐详情
          const response = await getBatteryPlanDetail(row.packageId);
          if (response.code === 200 && response.data) {
            this.dialogTitle = "编辑换电套餐";
            this.formData = this.convertBatteryBackendToFrontend(response.data);
            this.dialogVisible = true;
          } else {
            ElMessage.error(response.msg || "获取套餐详情失败");
          }
        } catch (error) {
          ElMessage.error("获取套餐详情失败");
          console.error(error);
        }
      }
    },
    // 删除
    handleDelete(row, type) {
      ElMessageBox.confirm(
        `确定要删除套餐"${row.packageName}"吗？`,
        "提示",
        {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning",
        }
      )
        .then(async () => {
          try {
            if (type === "charging") {
              const response = await deleteChargePlan(row.packageId);
              if (response.code === 200) {
                ElMessage.success(response.msg || "删除成功");
                this.fetchPackageList(type);
              } else {
                ElMessage.error(response.msg || "删除失败");
              }
            } else {
              const response = await deleteBatteryPlan(row.packageId);
              if (response.code === 200) {
                ElMessage.success(response.msg || "删除成功");
                this.fetchPackageList(type);
              } else {
                ElMessage.error(response.msg || "删除失败");
              }
            }
          } catch (error) {
            ElMessage.error("删除失败");
            console.error(error);
          }
        })
        .catch(() => {});
    },
    // 状态变更
    async handleStatusChange(row, type) {
      const oldStatus = row.status === 1 ? 0 : 1; // 保存旧状态用于回滚
      try {
        if (type === "charging") {
          const updateData = this.convertChargeFrontendToBackend(row);
          const response = await updateChargePlan(row.packageId, updateData);
          if (response.code === 200) {
            ElMessage.success(response.msg || "状态更新成功");
          } else {
            ElMessage.error(response.msg || "状态更新失败");
            row.status = oldStatus; // 回滚状态
          }
        } else {
          const updateData = this.convertBatteryFrontendToBackend(row);
          const response = await updateBatteryPlan(row.packageId, updateData);
          if (response.code === 200) {
            ElMessage.success(response.msg || "状态更新成功");
          } else {
            ElMessage.error(response.msg || "状态更新失败");
            row.status = oldStatus; // 回滚状态
          }
        }
      } catch (error) {
        ElMessage.error("状态更新失败");
        row.status = oldStatus; // 回滚状态
        console.error(error);
      }
    },
    // 提交表单
    handleSubmit() {
      this.$refs.formRef.validate(async (valid) => {
        if (valid) {
          try {
            if (this.formData.packageType === "charging") {
              // 充电套餐API调用
              if (this.formData.packageId) {
                // 更新
                const updateData = this.convertChargeFrontendToBackend(this.formData);
                const response = await updateChargePlan(this.formData.packageId, updateData);
                if (response.code === 200) {
                  ElMessage.success(response.msg || "更新成功");
                  this.dialogVisible = false;
                  this.fetchPackageList("charging");
                } else {
                  ElMessage.error(response.msg || "更新失败");
                }
              } else {
                // 创建
                if (!this.adminId) {
                  ElMessage.error("无法获取管理员ID，请重新登录");
                  return;
                }
                const createData = {
                  adminId: this.adminId,
                  ...this.convertChargeFrontendToBackend(this.formData),
                };
                const response = await createChargePlan(createData);
                if (response.code === 200) {
                  ElMessage.success(response.msg || "创建成功");
                  this.dialogVisible = false;
                  this.fetchPackageList("charging");
                } else {
                  ElMessage.error(response.msg || "创建失败");
                }
              }
            } else {
              // 换电套餐API调用
              if (this.formData.packageId) {
                // 更新
                const updateData = this.convertBatteryFrontendToBackend(this.formData);
                const response = await updateBatteryPlan(this.formData.packageId, updateData);
                if (response.code === 200) {
                  ElMessage.success(response.msg || "更新成功");
                  this.dialogVisible = false;
                  this.fetchPackageList("swap");
                } else {
                  ElMessage.error(response.msg || "更新失败");
                }
              } else {
                // 创建
                if (!this.adminId) {
                  ElMessage.error("无法获取管理员ID，请重新登录");
                  return;
                }
                const createData = {
                  adminId: this.adminId,
                  ...this.convertBatteryFrontendToBackend(this.formData),
                };
                const response = await createBatteryPlan(createData);
                if (response.code === 200) {
                  ElMessage.success(response.msg || "创建成功");
                  this.dialogVisible = false;
                  this.fetchPackageList("swap");
                } else {
                  ElMessage.error(response.msg || "创建失败");
                }
              }
            }
          } catch (error) {
            ElMessage.error(this.formData.packageId ? "更新失败" : "创建失败");
            console.error(error);
          }
        }
      });
    },
    // 对话框关闭
    handleDialogClose() {
      this.$refs.formRef?.resetFields();
    },
    // 分页大小变更
    handleSizeChange(type, size) {
      if (type === "charging") {
        this.chargingPagination.size = size;
        this.chargingPagination.page = 1;
      } else {
        this.swapPagination.size = size;
        this.swapPagination.page = 1;
      }
      this.fetchPackageList(type);
    },
    // 页码变更
    handlePageChange(type, page) {
      if (type === "charging") {
        this.chargingPagination.page = page;
      } else {
        this.swapPagination.page = page;
      }
      this.fetchPackageList(type);
    },
    // 格式化日期时间
    formatDateTime(dateTime) {
      if (!dateTime) return "-";
      return dayjs(dateTime).format("YYYY-MM-DD HH:mm:ss");
    },
  },
};
</script>

<style lang="scss" scoped>
.package-management-container {
  padding: 20px;
  background: #f0f2f5;
  min-height: 100vh;

  .header-section {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    background: #fff;
    padding: 20px;
    border-radius: 8px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);

    .page-title {
      margin: 0;
      color: #303133;
      font-size: 20px;
      font-weight: 600;
    }
  }

  .tabs-card {
    border-radius: 8px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);

    :deep(.el-tabs__header) {
      margin-bottom: 20px;
    }

    :deep(.el-tabs__nav-wrap::after) {
      background-color: transparent;
    }
  }

  .search-card {
    margin-bottom: 20px;
    border-radius: 8px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);

    .search-form {
      margin: 0;
    }
  }

  .table-card {
    border-radius: 8px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);

    .price-text {
      color: #f56c6c;
      font-weight: 600;
      font-size: 14px;
    }

    .pagination-container {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }
  }
}

:deep(.el-table) {
  .el-table__header {
    th {
      background: #f5f7fa;
      color: #606266;
      font-weight: 600;
    }
  }

  .el-table__body {
    td {
      padding: 12px 0;
    }
  }
}
</style>

