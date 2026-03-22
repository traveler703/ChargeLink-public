<template>
  <div class="pricing-policy-container">
    <!-- 电价设置卡片 -->
    <el-card shadow="never" class="price-setting-card">
      <template #header>
        <div class="card-header">
          <span>电价设置</span>
        </div>
      </template>
      
      <div class="price-setting-content">
        <div class="price-input-group">
          <label class="price-label">峰时电价 (元/kWh)</label>
          <el-input-number
            v-model="peakPrice"
            :min="0"
            :precision="2"
            :step="0.1"
            controls-position="right"
            class="price-input"
          />
        </div>
        
        <div class="price-input-group">
          <label class="price-label">平时电价 (元/kWh)</label>
          <el-input-number
            v-model="normalPrice"
            :min="0"
            :precision="2"
            :step="0.1"
            controls-position="right"
            class="price-input"
          />
        </div>
        
        <div class="save-button-container">
          <el-button type="primary" @click="savePriceSettings">保存设置</el-button>
        </div>
      </div>
    </el-card>
    
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>定价策略列表</span>
        </div>
      </template>
      
      <el-table 
        :data="filteredPolicies" 
        style="width: 100%"
        row-key="policyId"
        v-loading="loading"
      >
        <el-table-column prop="policyId" label="策略ID" min-width="120">
          <template #default="{ row }">
            <span>策略#{{ row.policyId }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="adminId" label="管理员ID" width="120" />
        <el-table-column prop="policyName" label="策略名称" min-width="200" />
        <el-table-column label="是否默认" width="120">
          <template #default="{ row }">
            <el-tag :type="row.isDefault ? 'success' : 'info'">
              {{ row.isDefault ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="effectiveDate" label="生效日期" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.effectiveDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="expiryDate" label="失效日期" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.expiryDate) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="text" @click="viewPolicyDetail(row)">详情</el-button>
            <el-button type="text" @click="editPolicy(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="totalPolicies"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 策略详情对话框 -->
    <el-dialog 
      v-model="detailDialogVisible" 
      title="定价策略详情"
      width="800px"
    >
      <el-descriptions :column="2" border v-if="detailPolicy">
        <el-descriptions-item label="策略ID">{{ detailPolicy.policyId }}</el-descriptions-item>
        <el-descriptions-item label="管理员ID">{{ detailPolicy.adminId }}</el-descriptions-item>
        <el-descriptions-item label="策略名称" :span="2">{{ detailPolicy.policyName }}</el-descriptions-item>
        <el-descriptions-item label="是否默认">
          <el-tag :type="detailPolicy.isDefault ? 'success' : 'info'">
            {{ detailPolicy.isDefault ? '是' : '否' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(detailPolicy.status)">
            {{ getStatusText(detailPolicy.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="生效日期" :span="2">
          {{ formatDateTime(detailPolicy.effectiveDate) }}
        </el-descriptions-item>
        <el-descriptions-item label="失效日期" :span="2">
          {{ formatDateTime(detailPolicy.expiryDate) }}
        </el-descriptions-item>
      </el-descriptions>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
          <el-button type="primary" @click="editPolicy(detailPolicy)">编辑</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 编辑策略对话框 -->
    <el-dialog 
      v-model="editDialogVisible" 
      :title="editingPolicy ? '编辑定价策略' : '新增定价策略'"
      width="600px"
    >
      <el-form
        ref="policyFormRef"
        :model="policyForm"
        :rules="policyRules"
        label-width="120px"
      >
        <el-form-item label="策略名称" prop="policyName">
          <el-input v-model="policyForm.policyName" placeholder="请输入策略名称" />
        </el-form-item>
        <el-form-item label="管理员ID" prop="adminId">
          <el-input-number v-model="policyForm.adminId" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="是否默认" prop="isDefault">
          <el-switch v-model="policyForm.isDefault" />
        </el-form-item>
        <el-form-item label="生效日期" prop="effectiveDate">
          <el-date-picker
            v-model="policyForm.effectiveDate"
            type="datetime"
            placeholder="选择生效日期"
            style="width: 100%"
            value-format="YYYY-MM-DDTHH:mm:ss.SSSZ"
          />
        </el-form-item>
        <el-form-item label="失效日期" prop="expiryDate">
          <el-date-picker
            v-model="policyForm.expiryDate"
            type="datetime"
            placeholder="选择失效日期"
            style="width: 100%"
            value-format="YYYY-MM-DDTHH:mm:ss.SSSZ"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="policyForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="激活" value="active" />
            <el-option label="禁用" value="inactive" />
            <el-option label="失效" value="not_active" />
            <el-option label="已过期" value="expired" />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="savePolicy">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { 
  getPricingPolicyList, 
  getPricingPolicyById,
  getPricingPoliciesByStatus,
  createPricingPolicy,
  updatePricingPolicy,
  deletePricingPolicy
} from "@/api/pricing";

export default {
  name: "PricingPolicy",
  props: {
    searchForm: {
      type: Object,
      default: () => ({
        policyId: "",
        policyName: "",
        status: ""
      })
    }
  },
  data() {
    return {
      peakPrice: 1.2, // 峰时电价
      normalPrice: 0.8, // 平时电价
      currentPage: 1,
      pageSize: 10,
      totalPolicies: 0,
      loading: false,
      policies: [],
      detailDialogVisible: false,
      detailPolicy: null,
      editDialogVisible: false,
      editingPolicy: null,
      policyForm: {
        policyName: "",
        adminId: 1,
        isDefault: false,
        effectiveDate: "",
        expiryDate: "",
        status: "active"
      },
      policyRules: {
        policyName: [
          { required: true, message: "请输入策略名称", trigger: "blur" }
        ],
        adminId: [
          { required: true, message: "请输入管理员ID", trigger: "blur" }
        ],
        effectiveDate: [
          { required: true, message: "请选择生效日期", trigger: "change" }
        ],
        expiryDate: [
          { required: true, message: "请选择失效日期", trigger: "change" }
        ],
        status: [
          { required: true, message: "请选择状态", trigger: "change" }
        ]
      }
    };
  },
  computed: {
    filteredPolicies() {
      // 直接返回从API获取的策略列表（已根据筛选条件获取）
      return this.policies;
    }
  },
  mounted() {
    this.fetchPolicies();
  },
  methods: {
    async fetchPolicies() {
      this.loading = true;
      try {
        const { policyId, policyName, status } = this.searchForm || {};
        let response;

        // 根据筛选条件选择API
        if (policyId) {
          // 根据策略ID获取单个策略
          response = await getPricingPolicyById(policyId);
          if (response && response.data) {
            this.policies = [response.data];
            this.totalPolicies = 1;
          } else {
            this.policies = [];
            this.totalPolicies = 0;
          }
        } else if (status) {
          // 根据状态获取策略列表
          response = await getPricingPoliciesByStatus(status, {
            currentPage: this.currentPage,
            pageSize: this.pageSize
          });
          if (response && response.data) {
            // API返回格式可能是 { list: [], total: 0 } 或直接是数组
            if (response.data.list) {
              this.policies = response.data.list || [];
              this.totalPolicies = response.data.total || 0;
            } else if (Array.isArray(response.data)) {
              this.policies = response.data;
              this.totalPolicies = response.data.length;
            } else {
              this.policies = [];
              this.totalPolicies = 0;
            }
          } else {
            this.policies = [];
            this.totalPolicies = 0;
          }
        } else {
          // 没有筛选条件，获取全部策略列表
          response = await getPricingPolicyList({
            currentPage: this.currentPage,
            pageSize: this.pageSize
          });
          if (response && response.data) {
            this.policies = response.data.list || [];
            this.totalPolicies = response.data.total || 0;
          } else {
            this.policies = [];
            this.totalPolicies = 0;
          }
        }
      } catch (error) {
        console.error("获取定价策略列表失败:", error);
        this.$message.error("获取定价策略列表失败");
        this.policies = [];
        this.totalPolicies = 0;
      } finally {
        this.loading = false;
      }
    },
    handleSizeChange(val) {
      this.pageSize = val;
      this.currentPage = 1;
      this.fetchPolicies();
    },
    handleCurrentChange(val) {
      this.currentPage = val;
      this.fetchPolicies();
    },
    getStatusText(status) {
      const statusMap = {
        "active": "激活",
        "inactive": "禁用",
        "not_active": "失效",
        "expired": "已过期"
      };
      return statusMap[status] || status;
    },
    getStatusType(status) {
      const typeMap = {
        "active": "success",
        "inactive": "warning",
        "not_active": "danger",
        "expired": "danger"
      };
      return typeMap[status] || "info";
    },
    formatDateTime(dateTime) {
      if (!dateTime) return '-';
      // 处理 ISO 8601 格式的日期时间
      const date = new Date(dateTime);
      if (isNaN(date.getTime())) return dateTime; // 如果无法解析，返回原值
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      const hours = String(date.getHours()).padStart(2, '0');
      const minutes = String(date.getMinutes()).padStart(2, '0');
      const seconds = String(date.getSeconds()).padStart(2, '0');
      return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
    },
    viewPolicyDetail(policy) {
      this.detailPolicy = { ...policy };
      this.detailDialogVisible = true;
    },
    editPolicy(policy) {
      this.editingPolicy = policy ? { ...policy } : null;
      if (policy) {
        this.policyForm = {
          policyName: policy.policyName || "",
          adminId: policy.adminId || 1,
          isDefault: policy.isDefault || false,
          effectiveDate: policy.effectiveDate || "",
          expiryDate: policy.expiryDate || "",
          status: policy.status || "active"
        };
      } else {
        this.policyForm = {
          policyName: "",
          adminId: 1,
          isDefault: false,
          effectiveDate: "",
          expiryDate: "",
          status: "active"
        };
      }
      this.detailDialogVisible = false;
      this.editDialogVisible = true;
      this.$nextTick(() => {
        if (this.$refs.policyFormRef) {
          this.$refs.policyFormRef.clearValidate();
        }
      });
    },
    async savePolicy() {
      this.$refs.policyFormRef.validate(async (valid) => {
        if (valid) {
          try {
            if (this.editingPolicy) {
              // 更新策略
              await updatePricingPolicy(this.editingPolicy.policyId, this.policyForm);
              this.$message.success("定价策略更新成功");
            } else {
              // 创建策略
              await createPricingPolicy(this.policyForm);
              this.$message.success("定价策略创建成功");
            }
            this.editDialogVisible = false;
            // 重新获取数据
            await this.fetchPolicies();
          } catch (error) {
            console.error("保存定价策略失败:", error);
            this.$message.error("保存定价策略失败，请重试");
          }
        }
      });
    },
    async savePriceSettings() {
      try {
        // TODO: 调用API保存电价设置
        // await savePriceSettings({ peakPrice: this.peakPrice, normalPrice: this.normalPrice });
        console.log("保存电价设置:", {
          peakPrice: this.peakPrice,
          normalPrice: this.normalPrice
        });
        this.$message.success("电价设置保存成功");
      } catch (error) {
        console.error("保存电价设置失败:", error);
        this.$message.error("保存电价设置失败，请重试");
      }
    }
  }
};
</script>

<style lang="scss" scoped>
.pricing-policy-container {
  padding: 20px;
  
  .price-setting-card {
    margin-bottom: 20px;
  }
  
  .price-setting-content {
    display: flex;
    align-items: flex-end;
    gap: 30px;
    flex-wrap: wrap;
    
    .price-input-group {
      display: flex;
      flex-direction: column;
      gap: 8px;
      
      .price-label {
        font-size: 14px;
        color: #606266;
        font-weight: 500;
      }
      
      .price-input {
        width: 200px;
      }
    }
    
    .save-button-container {
      margin-left: auto;
    }
  }
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-weight: bold;
  }
  
  .pagination-container {
    margin-top: 20px;
    text-align: right;
  }
}
</style>

