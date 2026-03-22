<template>
  <div class="pricing-policy-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>充电策略列表</span>
        </div>
      </template>
      
      <!-- 筛选表单 -->
      <div class="filter-section">
        <el-form :model="filterForm" :inline="true" class="filter-form">
          <el-form-item label="策略类型">
            <el-select v-model="filterForm.type" placeholder="请选择类型" clearable style="width: 150px">
              <el-option label="默认策略" value="default" />
              <el-option label="城市策略" value="city" />
              <el-option label="区县策略" value="district" />
            </el-select>
          </el-form-item>
          <el-form-item label="省份">
            <el-input v-model="filterForm.province" placeholder="请输入省份" clearable style="width: 150px" />
          </el-form-item>
          <el-form-item label="城市">
            <el-input v-model="filterForm.city" placeholder="请输入城市" clearable style="width: 150px" />
          </el-form-item>
          <el-form-item label="区县">
            <el-input v-model="filterForm.district" placeholder="请输入区县" clearable style="width: 150px" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleFilter">筛选</el-button>
            <el-button @click="handleResetFilter">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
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
        <el-table-column prop="type" label="策略类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getScopeTypeTagType(row.type)">
              {{ getScopeTypeText(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="province" label="省份" width="120" />
        <el-table-column prop="city" label="城市" width="120" />
        <el-table-column prop="district" label="区县" width="120" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="text" @click="viewPolicyDetail(row)">详情</el-button>
            <el-button 
              v-if="row.status === 'active'" 
              type="text" 
              style="color: #f56c6c;"
              @click="handleStopPolicy(row)"
            >
              停止策略
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container" v-if="totalPolicies > 0">
        <span>共 {{ totalPolicies }} 条记录</span>
      </div>
    </el-card>
    
    <!-- 策略详情对话框 -->
    <el-dialog 
      v-model="detailDialogVisible" 
      title="充电策略详情"
      width="900px"
    >
      <el-descriptions :column="2" border v-if="detailPolicy">
        <el-descriptions-item label="策略ID">{{ detailPolicy.policyId }}</el-descriptions-item>
        <el-descriptions-item label="管理员ID">{{ detailPolicy.adminId }}</el-descriptions-item>
        <el-descriptions-item label="策略名称" :span="2">{{ detailPolicy.policyName }}</el-descriptions-item>
        <el-descriptions-item label="适用资源" :span="2">
          {{ getResourceText(detailPolicy.applicableResource) }}
        </el-descriptions-item>
        <el-descriptions-item label="策略类型">
          <el-tag :type="getScopeTypeTagType(detailPolicy.type)">
            {{ getScopeTypeText(detailPolicy.type) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(detailPolicy.status)">
            {{ getStatusText(detailPolicy.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="省份">
          {{ detailPolicy.province || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="城市">
          {{ detailPolicy.city || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="区县" :span="2">
          {{ detailPolicy.district || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">
          {{ detailPolicy.description || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="生效日期" :span="2">
          {{ formatDateTime(detailPolicy.effectiveDate) }}
        </el-descriptions-item>
        <el-descriptions-item label="失效日期" :span="2">
          {{ formatDateTime(detailPolicy.expiryDate) }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">
          {{ formatDateTime(detailPolicy.createdTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="规则定义" :span="2">
          <div class="rule-definition-content">
            <div v-if="parsedRuleDefinition" class="rule-details">
              <div v-if="parsedRuleDefinition.type === 'standard'" class="rule-item">
                <div class="rule-item-label">策略类型：</div>
                <div class="rule-item-value">标准定价策略</div>
              </div>
              <div v-if="parsedRuleDefinition.type === 'standard' && parsedRuleDefinition.basePrice !== undefined" class="rule-item">
                <div class="rule-item-label">基础价格：</div>
                <div class="rule-item-value">¥{{ parsedRuleDefinition.basePrice }}/kWh</div>
              </div>
              <div v-if="parsedRuleDefinition.type === 'standard' && parsedRuleDefinition.peakPrice !== undefined" class="rule-item">
                <div class="rule-item-label">高峰价格：</div>
                <div class="rule-item-value">¥{{ parsedRuleDefinition.peakPrice }}/kWh</div>
              </div>
              <div v-if="parsedRuleDefinition.type === 'standard' && parsedRuleDefinition.hourlyPrice !== undefined" class="rule-item">
                <div class="rule-item-label">小时价格：</div>
                <div class="rule-item-value">¥{{ parsedRuleDefinition.hourlyPrice }}/小时</div>
              </div>
              <div v-if="parsedRuleDefinition.type === 'standard' && parsedRuleDefinition.peakHours && parsedRuleDefinition.peakHours.length > 0" class="rule-item">
                <div class="rule-item-label">高峰时段：</div>
                <div class="rule-item-value">
                  <div v-for="(peakHour, index) in parsedRuleDefinition.peakHours" :key="index" style="margin-bottom: 4px;">
                    {{ peakHour.start }} - {{ peakHour.end }}
                  </div>
                </div>
              </div>
              <div v-if="parsedRuleDefinition.type === 'monthly'" class="rule-item">
                <div class="rule-item-label">策略类型：</div>
                <div class="rule-item-value">月套餐定价策略</div>
              </div>
              <div v-if="parsedRuleDefinition.type === 'monthly' && parsedRuleDefinition.count !== undefined" class="rule-item">
                <div class="rule-item-label">折扣比例：</div>
                <div class="rule-item-value">{{ (parsedRuleDefinition.count * 10).toFixed(0) }}折 ({{ (parsedRuleDefinition.count * 100).toFixed(0) }}%)</div>
              </div>
              <div v-if="parsedRuleDefinition.type === 'count'" class="rule-item">
                <div class="rule-item-label">策略类型：</div>
                <div class="rule-item-value">次数定价策略</div>
              </div>
              <div v-if="parsedRuleDefinition.type === 'count' && parsedRuleDefinition.count !== undefined" class="rule-item">
                <div class="rule-item-label">次数：</div>
                <div class="rule-item-value">{{ parsedRuleDefinition.count }}次</div>
              </div>
            </div>
            <div v-else class="rule-raw">
              <pre>{{ detailPolicy.ruleDefinition }}</pre>
            </div>
          </div>
        </el-descriptions-item>
      </el-descriptions>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 编辑基础充电定价策略对话框 -->
    <el-dialog 
      v-model="editStandardPolicyDialogVisible" 
      title="编辑基础充电定价策略"
      width="900px"
    >
      <el-form
        ref="standardPolicyFormRef"
        :model="standardPolicyForm"
        :rules="standardPolicyFormRules"
        label-width="120px"
      >
        <el-form-item label="策略名称" prop="policyName">
          <el-input v-model="standardPolicyForm.policyName" placeholder="请输入策略名称" />
        </el-form-item>
        <el-form-item label="管理员ID">
          <el-input :value="currentAdminId" disabled style="width: 100%" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input 
            v-model="standardPolicyForm.description" 
            type="textarea" 
            :rows="3"
            placeholder="请输入策略描述"
          />
        </el-form-item>
        <el-form-item label="基础价格" prop="normalPrice">
          <el-input-number 
            v-model="standardPolicyForm.normalPrice" 
            :min="0" 
            :precision="2"
            :step="0.1"
            controls-position="right"
            style="width: 100%"
          />
          <span style="margin-left: 10px; color: #909399;">元/kWh</span>
        </el-form-item>
        <el-form-item label="高峰价格" prop="peakPrice">
          <el-input-number 
            v-model="standardPolicyForm.peakPrice" 
            :min="0" 
            :precision="2"
            :step="0.1"
            controls-position="right"
            style="width: 100%"
          />
          <span style="margin-left: 10px; color: #909399;">元/kWh</span>
        </el-form-item>
        <el-form-item label="高峰时段" prop="peakHours">
          <div v-for="(peakHour, index) in standardPolicyForm.peakHours" :key="index" style="margin-bottom: 10px; display: flex; align-items: center; gap: 10px;">
            <el-time-picker
              v-model="peakHour.start"
              format="HH:mm"
              value-format="HH:mm"
              placeholder="开始时间"
              style="width: 150px"
            />
            <span>至</span>
            <el-time-picker
              v-model="peakHour.end"
              format="HH:mm"
              value-format="HH:mm"
              placeholder="结束时间"
              style="width: 150px"
            />
            <el-button 
              type="danger" 
              size="small" 
              @click="removePeakHour(index)"
              v-if="standardPolicyForm.peakHours.length > 1"
            >
              删除
            </el-button>
          </div>
          <el-button type="primary" size="small" @click="addPeakHour">添加时段</el-button>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editStandardPolicyDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveStandardPolicy">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 编辑策略对话框 -->
    <el-dialog 
      v-model="editDialogVisible" 
      :title="editingPolicy ? '编辑充电策略' : '新增充电策略'"
      width="700px"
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
        <el-form-item label="管理员ID">
          <el-input :value="currentAdminId" disabled style="width: 100%" />
        </el-form-item>
        <el-form-item label="策略类型" prop="type">
          <el-select v-model="policyForm.type" placeholder="请选择策略类型" style="width: 100%" @change="handleTypeChange">
            <el-option label="默认策略" value="default" />
            <el-option label="城市策略" value="city" />
            <el-option label="区县策略" value="district" />
          </el-select>
        </el-form-item>
        <el-form-item 
          v-if="policyForm.type === 'city' || policyForm.type === 'district'" 
          label="省份" 
          prop="province"
        >
          <el-input v-model="policyForm.province" placeholder="请输入省份" />
        </el-form-item>
        <el-form-item 
          v-if="policyForm.type === 'city' || policyForm.type === 'district'" 
          label="城市" 
          prop="city"
        >
          <el-input v-model="policyForm.city" placeholder="请输入城市" />
        </el-form-item>
        <el-form-item 
          v-if="policyForm.type === 'district'" 
          label="区县" 
          prop="district"
        >
          <el-input v-model="policyForm.district" placeholder="请输入区县" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input 
            v-model="policyForm.description" 
            type="textarea" 
            :rows="3"
            placeholder="请输入策略描述"
          />
        </el-form-item>
        <el-form-item label="基础价格" prop="basePrice">
          <el-input-number 
            v-model="policyForm.basePrice" 
            :min="0" 
            :precision="2"
            :step="0.1"
            controls-position="right"
            style="width: 100%"
          />
          <span style="margin-left: 10px; color: #909399;">元/kWh</span>
        </el-form-item>
        <el-form-item label="高峰价格" prop="peakPrice">
          <el-input-number 
            v-model="policyForm.peakPrice" 
            :min="0" 
            :precision="2"
            :step="0.1"
            controls-position="right"
            style="width: 100%"
          />
          <span style="margin-left: 10px; color: #909399;">元/kWh</span>
        </el-form-item>
        <el-form-item label="高峰时段" prop="peakHours">
          <div v-for="(peakHour, index) in policyForm.peakHours" :key="index" style="margin-bottom: 10px; display: flex; align-items: center; gap: 10px;">
            <el-time-picker
              v-model="peakHour.start"
              format="HH:mm"
              value-format="HH:mm"
              placeholder="开始时间"
              style="width: 150px"
            />
            <span>至</span>
            <el-time-picker
              v-model="peakHour.end"
              format="HH:mm"
              value-format="HH:mm"
              placeholder="结束时间"
              style="width: 150px"
            />
            <el-button 
              type="danger" 
              size="small" 
              @click="removePolicyPeakHour(index)"
              v-if="policyForm.peakHours.length > 1"
            >
              删除
            </el-button>
          </div>
          <el-button type="primary" size="small" @click="addPolicyPeakHour">添加时段</el-button>
        </el-form-item>
        <el-form-item label="生效日期" prop="effectiveDate">
          <el-date-picker
            v-model="policyForm.effectiveDate"
            type="datetime"
            placeholder="选择生效日期"
            style="width: 100%"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="失效日期" prop="expiryDate">
          <el-date-picker
            v-model="policyForm.expiryDate"
            type="datetime"
            placeholder="选择失效日期（可选）"
            style="width: 100%"
            value-format="YYYY-MM-DDTHH:mm:ss"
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
  getChargingPolicyList, 
  getChargingPolicyById,
  getChargingPoliciesByStatus,
  createChargingPolicy,
  updateChargingPolicy,
  deleteChargingPolicy,
  getPriceStrategiesByResource,
  createPriceStrategy,
  getPriceStrategiesByFilters,
  stopPriceStrategy
} from "@/api/pricing";

export default {
  name: "ChargingPolicy",
  data() {
    return {
      totalPolicies: 0,
      loading: false,
      policies: [],
      filterForm: {
        type: '',
        province: '',
        city: '',
        district: ''
      },
      detailDialogVisible: false,
      detailPolicy: null,
      editDialogVisible: false,
      editingPolicy: null,
      editStandardPolicyDialogVisible: false,
      pricingConfig: {
        peakPrice: 1.2,
        normalPrice: 0.8
      },
      originalPricingConfig: {
        peakPrice: 1.2,
        normalPrice: 0.8
      },
      standardPolicyForm: {
        policyName: "",
        adminId: 1,
        description: "",
        normalPrice: 0.8,
        peakPrice: 1.2,
        peakHours: [
          { start: "08:00", end: "12:00" },
          { start: "14:00", end: "18:00" }
        ]
      },
      standardPolicyFormRules: {
        policyName: [
          { required: true, message: "请输入策略名称", trigger: "blur" }
        ],
        normalPrice: [
          { required: true, message: "请输入基础价格", trigger: "blur" }
        ],
        peakPrice: [
          { required: true, message: "请输入高峰价格", trigger: "blur" }
        ]
      },
      policyForm: {
        policyName: "",
        type: "",
        province: "",
        city: "",
        district: "",
        description: "",
        basePrice: 1.5,
        peakPrice: 2.0,
        peakHours: [
          { start: "08:00", end: "12:00" },
          { start: "14:00", end: "18:00" }
        ],
        effectiveDate: "",
        expiryDate: "",
        status: "active"
      },
      policyRules: {
        policyName: [
          { required: true, message: "请输入策略名称", trigger: "blur" }
        ],
        type: [
          { required: true, message: "请选择策略类型", trigger: "change" }
        ],
        basePrice: [
          { required: true, message: "请输入基础价格", trigger: "blur" },
          { type: 'number', min: 0, message: "基础价格必须大于等于0", trigger: "blur" }
        ],
        peakPrice: [
          { required: true, message: "请输入高峰价格", trigger: "blur" },
          { type: 'number', min: 0, message: "高峰价格必须大于等于0", trigger: "blur" }
        ],
        province: [
          { 
            validator: (rule, value, callback) => {
              if ((this.policyForm.type === 'city' || this.policyForm.type === 'district') && !value) {
                callback(new Error('请输入省份'));
              } else {
                callback();
              }
            }, 
            trigger: "blur" 
          }
        ],
        city: [
          { 
            validator: (rule, value, callback) => {
              if ((this.policyForm.type === 'city' || this.policyForm.type === 'district') && !value) {
                callback(new Error('请输入城市'));
              } else {
                callback();
              }
            }, 
            trigger: "blur" 
          }
        ],
        district: [
          { 
            validator: (rule, value, callback) => {
              if (this.policyForm.type === 'district' && !value) {
                callback(new Error('请输入区县'));
              } else {
                callback();
              }
            }, 
            trigger: "blur" 
          }
        ],
        effectiveDate: [
          { required: true, message: "请选择生效日期", trigger: "change" }
        ],
        status: [
          { required: true, message: "请选择状态", trigger: "change" }
        ]
      }
    };
  },
  computed: {
    filteredPolicies() {
      return this.policies;
    },
    activePolicies() {
      // 获取当前激活状态的策略，排除standard类型（因为standard已经在第一个卡片显示）
      const active = this.policies.filter(policy => 
        policy.status === 'active' && policy.type !== 'standard'
      );
      return active.slice(0, 1); // 第三个位置只显示一个策略
    },
    activeStandardPolicy() {
      // 获取激活状态的standard类型策略
      return this.policies.find(policy => 
        policy.status === 'active' && policy.type === 'standard'
      );
    },
    currentAdminId() {
      // 从store获取管理员ID
      return (this.$store?.getters['user/adminId']) || (JSON.parse(localStorage.getItem('operationStaff')||'null')?.adminId) || 1;
    },
    parsedRuleDefinition() {
      if (!this.detailPolicy || !this.detailPolicy.ruleDefinition) {
        return null;
      }
      try {
        // ruleDefinition是JSON字符串，需要解析
        const parsed = typeof this.detailPolicy.ruleDefinition === 'string' 
          ? JSON.parse(this.detailPolicy.ruleDefinition) 
          : this.detailPolicy.ruleDefinition;
        return parsed;
      } catch (error) {
        console.error("解析规则定义失败:", error);
        return null;
      }
    }
  },
  watch: {
    activeStandardPolicy: {
      handler(newPolicy) {
        if (newPolicy) {
          // 当找到激活的standard策略时，更新定价配置
          this.updatePricingConfigFromPolicy(newPolicy);
        }
      },
      immediate: true
    }
  },
  mounted() {
    this.fetchPolicies();
  },
  methods: {
    async fetchPolicies() {
      this.loading = true;
      try {
        // 检查是否有筛选条件
        const hasFilter = this.filterForm.type || 
                         this.filterForm.province || 
                         this.filterForm.city || 
                         this.filterForm.district;
        
        let response;
        if (hasFilter) {
          // 使用筛选API
          const params = {
            applicableResource: 'charging_pile',
            type: this.filterForm.type || undefined,
            province: this.filterForm.province || undefined,
            city: this.filterForm.city || undefined,
            district: this.filterForm.district || undefined
          };
          // 移除空值
          Object.keys(params).forEach(key => {
            if (params[key] === undefined || params[key] === '') {
              delete params[key];
            }
          });
          response = await getPriceStrategiesByFilters(params);
        } else {
          // 使用原有的API获取充电桩的价格策略列表
          response = await getPriceStrategiesByResource('charging_pile');
        }
        
        if (response && response.data) {
          // API返回的是数组格式
          this.policies = Array.isArray(response.data) ? response.data : [];
          this.totalPolicies = this.policies.length;
        } else {
          this.policies = [];
          this.totalPolicies = 0;
        }
      } catch (error) {
        console.error("获取充电策略列表失败:", error);
        this.$message.error("获取充电策略列表失败");
        this.policies = [];
        this.totalPolicies = 0;
      } finally {
        this.loading = false;
      }
    },
    handleFilter() {
      this.fetchPolicies();
    },
    handleResetFilter() {
      this.filterForm = {
        type: '',
        province: '',
        city: '',
        district: ''
      };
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
    getTypeText(type) {
      const typeMap = {
        "standard": "标准定价",
        "monthly": "月套餐",
        "count": "次数定价"
      };
      return typeMap[type] || type;
    },
    getTypeTagType(type) {
      const typeMap = {
        "standard": "primary",
        "monthly": "success",
        "count": "warning"
      };
      return typeMap[type] || "info";
    },
    getScopeTypeText(type) {
      const typeMap = {
        "default": "默认策略",
        "city": "城市策略",
        "district": "区县策略"
      };
      return typeMap[type] || type || '-';
    },
    getScopeTypeTagType(type) {
      const typeMap = {
        "default": "success",
        "city": "primary",
        "district": "warning"
      };
      return typeMap[type] || "info";
    },
    handleBusinessError(error, defaultMessage) {
      // 检查是否是业务逻辑错误
      let errorMessage = error?.response?.data?.msg || error?.response?.data?.message || error?.message || defaultMessage;
      
      // 移除"操作失败："前缀（如果存在）
      if (errorMessage && errorMessage.startsWith("操作失败：")) {
        errorMessage = errorMessage.replace("操作失败：", "");
      }
      
      // 判断是否是业务逻辑错误（如已存在策略等）
      const isBusinessError = errorMessage.includes("已存在") || 
                             errorMessage.includes("只能有一个") ||
                             errorMessage.includes("该省市已存在") ||
                             errorMessage.includes("该省市区已存在");
      
      if (isBusinessError) {
        // 业务逻辑错误显示为警告提示
        this.$message.warning(errorMessage);
      } else {
        // 其他错误显示为错误提示
        this.$message.error(errorMessage);
      }
    },
    getResourceText(resource) {
      const resourceMap = {
        "charging_pile": "充电桩",
        "charging_cabinet": "换电柜"
      };
      return resourceMap[resource] || resource;
    },
    formatDateTime(dateTime) {
      if (!dateTime) return '-';
      const date = new Date(dateTime);
      if (isNaN(date.getTime())) return dateTime;
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      const hours = String(date.getHours()).padStart(2, '0');
      const minutes = String(date.getMinutes()).padStart(2, '0');
      const seconds = String(date.getSeconds()).padStart(2, '0');
      return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
    },
    formatDate(dateTime) {
      if (!dateTime) return '-';
      const date = new Date(dateTime);
      if (isNaN(date.getTime())) return dateTime;
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      return `${year}-${month}-${day}`;
    },
    viewPolicyDetail(policy) {
      this.detailPolicy = { ...policy };
      this.detailDialogVisible = true;
    },
    async handleStopPolicy(policy) {
      try {
        await this.$confirm(
          `确定要停止策略"${policy.policyName}"吗？停止后策略状态将变为失效，并记录失效时间。`,
          "确认停止",
          {
            confirmButtonText: "确定",
            cancelButtonText: "取消",
            type: "warning",
          }
        );
        
        await stopPriceStrategy(policy.policyId);
        this.$message.success("策略已停止");
        // 重新获取策略列表
        await this.fetchPolicies();
      } catch (error) {
        if (error !== "cancel") {
          console.error("停止策略失败:", error);
          // 检查是否是业务逻辑错误，如果是，拦截器已经显示了警告，这里不需要再显示
          let errorMessage = "";
          if (error?.response?.data?.msg) {
            errorMessage = error.response.data.msg;
          } else if (error?.response?.data?.message) {
            errorMessage = error.response.data.message;
          } else if (typeof error === 'string') {
            try {
              const match = error.match(/"msg":"([^"]+)"/);
              if (match) {
                errorMessage = match[1];
              }
            } catch (e) {
              // 忽略解析错误
            }
          } else if (error?.message) {
            errorMessage = error.message;
          }
          
          const normalizedMsg = errorMessage ? errorMessage.trim() : "";
          const isBusinessError = normalizedMsg && (
            normalizedMsg.includes("已存在") || 
            normalizedMsg.includes("只能有一个") ||
            normalizedMsg.includes("该省市已存在") ||
            normalizedMsg.includes("该省市区已存在") ||
            normalizedMsg.includes("业务逻辑错误") ||
            normalizedMsg.includes("业务验证失败") ||
            normalizedMsg.includes("default类型的策略") ||
            normalizedMsg.includes("city类型的策略") ||
            normalizedMsg.includes("district类型的策略")
          );
          
          // 只有非业务逻辑错误才显示错误提示（业务逻辑错误已在拦截器中显示为警告）
          if (!isBusinessError) {
            this.$message.error("停止策略失败，请重试");
          }
        }
      }
    },
    handleAddPolicy() {
      this.editPolicy(null);
    },
    editPolicy(policy) {
      this.editingPolicy = policy ? { ...policy } : null;
      if (policy) {
        // 解析规则定义中的定价信息
        let basePrice = 1.5;
        let peakPrice = 2.0;
        let peakHours = [
          { start: "08:00", end: "12:00" },
          { start: "14:00", end: "18:00" }
        ];
        
        if (policy.ruleDefinition) {
          try {
            const ruleDef = typeof policy.ruleDefinition === 'string' 
              ? JSON.parse(policy.ruleDefinition) 
              : policy.ruleDefinition;
            
            if (ruleDef.type === 'standard') {
              basePrice = ruleDef.basePrice || 1.5;
              peakPrice = ruleDef.peakPrice || 2.0;
              peakHours = ruleDef.peakHours && ruleDef.peakHours.length > 0 
                ? ruleDef.peakHours 
                : [
                    { start: "08:00", end: "12:00" },
                    { start: "14:00", end: "18:00" }
                  ];
            }
          } catch (e) {
            console.error("解析规则定义失败:", e);
          }
        }
        
        this.policyForm = {
          policyName: policy.policyName || "",
          type: policy.type || "",
          province: policy.province || "",
          city: policy.city || "",
          district: policy.district || "",
          description: policy.description || "",
          basePrice: basePrice,
          peakPrice: peakPrice,
          peakHours: peakHours,
          effectiveDate: policy.effectiveDate || "",
          expiryDate: policy.expiryDate || "",
          status: policy.status || "active"
        };
      } else {
        this.policyForm = {
          policyName: "",
          type: "",
          province: "",
          city: "",
          district: "",
          description: "",
          basePrice: 1.5,
          peakPrice: 2.0,
          peakHours: [
            { start: "08:00", end: "12:00" },
            { start: "14:00", end: "18:00" }
          ],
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
    handleTypeChange() {
      // 当类型改变时，清空不需要的字段
      if (this.policyForm.type === 'default') {
        this.policyForm.province = '';
        this.policyForm.city = '';
        this.policyForm.district = '';
      } else if (this.policyForm.type === 'city') {
        this.policyForm.district = '';
      }
      // 清除验证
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
            // 构建规则定义（默认使用标准定价策略）
            const ruleDefinition = {
              type: "standard",
              basePrice: 1.5,
              peakPrice: 2.0,
              peakHours: [
                { start: "08:00", end: "12:00" },
                { start: "14:00", end: "18:00" }
              ]
            };

            // 构建请求数据
            const requestData = {
              adminId: this.currentAdminId,
              policyName: this.policyForm.policyName,
              applicableResource: "charging_pile",
              type: this.policyForm.type,
              province: this.policyForm.type === 'default' ? null : (this.policyForm.province?.trim() || null),
              city: this.policyForm.type === 'default' ? null : (this.policyForm.city?.trim() || null),
              district: (this.policyForm.type === 'default' || this.policyForm.type === 'city') ? null : (this.policyForm.district?.trim() || null),
              description: this.policyForm.description?.trim() || "",
              ruleDefinition: JSON.stringify(ruleDefinition),
              effectiveDate: this.policyForm.effectiveDate,
              expiryDate: this.policyForm.expiryDate?.trim() || null,
              status: this.policyForm.status
            };

            if (this.editingPolicy) {
              // 更新策略
              requestData.policyId = this.editingPolicy.policyId;
              await updateChargingPolicy(this.editingPolicy.policyId, requestData);
              this.$message.success("充电策略更新成功");
            } else {
              // 创建策略
              await createPriceStrategy(requestData);
              this.$message.success("充电策略创建成功");
            }
            this.editDialogVisible = false;
            await this.fetchPolicies();
          } catch (error) {
            console.error("保存充电策略失败:", error);
            // 检查是否是业务逻辑错误，如果是，拦截器已经显示了警告，这里不需要再显示
            // 从多个可能的错误对象结构中提取错误消息
            let errorMessage = "";
            if (error?.response?.data?.msg) {
              errorMessage = error.response.data.msg;
            } else if (error?.response?.data?.message) {
              errorMessage = error.response.data.message;
            } else if (typeof error === 'string') {
              // 拦截器 reject 的字符串，尝试解析 JSON
              try {
                const match = error.match(/"msg":"([^"]+)"/);
                if (match) {
                  errorMessage = match[1];
                }
              } catch (e) {
                // 忽略解析错误
              }
            } else if (error?.message) {
              errorMessage = error.message;
            }
            
            const normalizedMsg = errorMessage ? errorMessage.trim() : "";
            const isBusinessError = normalizedMsg && (
              normalizedMsg.includes("已存在") || 
              normalizedMsg.includes("只能有一个") ||
              normalizedMsg.includes("该省市已存在") ||
              normalizedMsg.includes("该省市区已存在") ||
              normalizedMsg.includes("业务逻辑错误") ||
              normalizedMsg.includes("业务验证失败") ||
              normalizedMsg.includes("default类型的策略") ||
              normalizedMsg.includes("city类型的策略") ||
              normalizedMsg.includes("district类型的策略")
            );
            
            // 只有非业务逻辑错误才显示错误提示（业务逻辑错误已在拦截器中显示为警告）
            if (!isBusinessError) {
              this.$message.error("保存充电策略失败，请重试");
            }
            // 业务逻辑错误已经在拦截器中显示为警告，这里不做任何处理
          }
        }
      });
    },
    async savePricingConfig() {
      try {
        // 检查价格是否改变
        const priceChanged = 
          Math.abs(this.pricingConfig.peakPrice - this.originalPricingConfig.peakPrice) > 0.01 ||
          Math.abs(this.pricingConfig.normalPrice - this.originalPricingConfig.normalPrice) > 0.01;
        
        if (!priceChanged) {
          this.$message.info("价格未发生改变，无需保存");
          return;
        }
        
        // 获取当前激活的standard策略的规则定义
        let ruleDefinition = {
          type: "standard",
          basePrice: this.pricingConfig.normalPrice,
          peakPrice: this.pricingConfig.peakPrice
        };
        
        // 如果存在激活的standard策略，复制其peakHours等其他信息
        if (this.activeStandardPolicy && this.activeStandardPolicy.ruleDefinition) {
          try {
            const existingRule = typeof this.activeStandardPolicy.ruleDefinition === 'string' 
              ? JSON.parse(this.activeStandardPolicy.ruleDefinition) 
              : this.activeStandardPolicy.ruleDefinition;
            
            // 只更新价格，保留其他信息（如peakHours等）
            ruleDefinition = {
              ...existingRule,
              basePrice: this.pricingConfig.normalPrice,
              peakPrice: this.pricingConfig.peakPrice
            };
          } catch (error) {
            console.error("解析现有策略规则失败:", error);
            // 如果解析失败，使用默认的peakHours
            ruleDefinition.peakHours = [
              { start: "08:00", end: "12:00" },
              { start: "14:00", end: "18:00" }
            ];
          }
        } else {
          // 如果没有现有策略，使用默认的peakHours
          ruleDefinition.peakHours = [
            { start: "08:00", end: "12:00" },
            { start: "14:00", end: "18:00" }
          ];
        }
        
        // 构建请求数据，使用现有策略的其他信息
        const requestData = {
          adminId: this.currentAdminId,
          policyName: this.activeStandardPolicy?.policyName || `基础充电定价策略_${Date.now()}`,
          applicableResource: "charging_pile",
          type: "standard",
          description: this.activeStandardPolicy?.description || `基础充电定价：平时电价${this.pricingConfig.normalPrice}元/kWh，峰时电价${this.pricingConfig.peakPrice}元/kWh`,
          ruleDefinition: JSON.stringify(ruleDefinition),
          status: "active"
        };
        
        // 调用API创建策略
        await createPriceStrategy(requestData);
        
        // 更新原始价格记录
        this.originalPricingConfig = {
          peakPrice: this.pricingConfig.peakPrice,
          normalPrice: this.pricingConfig.normalPrice
        };
        
        this.$message.success("保存设置成功");
        
        // 重新获取策略列表
        await this.fetchPolicies();
      } catch (error) {
        console.error("保存电价配置失败:", error);
        // 检查是否是业务逻辑错误，如果是，拦截器已经显示了警告，这里不需要再显示
        let errorMessage = "";
        if (error?.response?.data?.msg) {
          errorMessage = error.response.data.msg;
        } else if (error?.response?.data?.message) {
          errorMessage = error.response.data.message;
        } else if (typeof error === 'string') {
          try {
            const match = error.match(/"msg":"([^"]+)"/);
            if (match) {
              errorMessage = match[1];
            }
          } catch (e) {
            // 忽略解析错误
          }
        } else if (error?.message) {
          errorMessage = error.message;
        }
        
        const normalizedMsg = errorMessage ? errorMessage.trim() : "";
        const isBusinessError = normalizedMsg && (
          normalizedMsg.includes("已存在") || 
          normalizedMsg.includes("只能有一个") ||
          normalizedMsg.includes("该省市已存在") ||
          normalizedMsg.includes("该省市区已存在") ||
          normalizedMsg.includes("业务逻辑错误") ||
          normalizedMsg.includes("业务验证失败") ||
          normalizedMsg.includes("default类型的策略") ||
          normalizedMsg.includes("city类型的策略") ||
          normalizedMsg.includes("district类型的策略")
        );
        
        // 只有非业务逻辑错误才显示错误提示（业务逻辑错误已在拦截器中显示为警告）
        if (!isBusinessError) {
          this.$message.error("保存设置失败，请重试");
        }
      }
    },
    updatePricingConfigFromPolicy(policy) {
      if (!policy || !policy.ruleDefinition) return;
      
      try {
        // 解析规则定义
        const ruleDefinition = typeof policy.ruleDefinition === 'string' 
          ? JSON.parse(policy.ruleDefinition) 
          : policy.ruleDefinition;
        
        // 更新定价配置
        if (ruleDefinition.type === 'standard') {
          if (ruleDefinition.peakPrice !== undefined) {
            this.pricingConfig.peakPrice = ruleDefinition.peakPrice;
          }
          if (ruleDefinition.basePrice !== undefined) {
            // 如果只有基础价格，将其作为平时电价
            this.pricingConfig.normalPrice = ruleDefinition.basePrice;
          }
          
          // 同时更新原始价格记录
          this.originalPricingConfig = {
            peakPrice: this.pricingConfig.peakPrice,
            normalPrice: this.pricingConfig.normalPrice
          };
        }
      } catch (error) {
        console.error("更新定价配置失败:", error);
      }
    },
    viewStandardPolicyDetail() {
      if (this.activeStandardPolicy) {
        this.viewPolicyDetail(this.activeStandardPolicy);
      }
    },
    editStandardPolicy() {
      // 初始化表单数据
      if (this.activeStandardPolicy) {
        this.standardPolicyForm.policyName = this.activeStandardPolicy.policyName || "";
        this.standardPolicyForm.adminId = this.currentAdminId;
        this.standardPolicyForm.description = this.activeStandardPolicy.description || "";
        
        // 解析规则定义
        if (this.activeStandardPolicy.ruleDefinition) {
          try {
            const ruleDefinition = typeof this.activeStandardPolicy.ruleDefinition === 'string' 
              ? JSON.parse(this.activeStandardPolicy.ruleDefinition) 
              : this.activeStandardPolicy.ruleDefinition;
            
            if (ruleDefinition.type === 'standard') {
              this.standardPolicyForm.normalPrice = ruleDefinition.basePrice || 0.8;
              this.standardPolicyForm.peakPrice = ruleDefinition.peakPrice || 1.2;
              this.standardPolicyForm.peakHours = ruleDefinition.peakHours || [
                { start: "08:00", end: "12:00" },
                { start: "14:00", end: "18:00" }
              ];
            }
          } catch (error) {
            console.error("解析策略规则失败:", error);
          }
        }
      } else {
        // 如果没有激活策略，使用默认值
        this.standardPolicyForm = {
          policyName: "",
          adminId: this.currentAdminId,
          description: "",
          normalPrice: this.pricingConfig.normalPrice,
          peakPrice: this.pricingConfig.peakPrice,
          peakHours: [
            { start: "08:00", end: "12:00" },
            { start: "14:00", end: "18:00" }
          ]
        };
      }
      
      this.editStandardPolicyDialogVisible = true;
      this.$nextTick(() => {
        if (this.$refs.standardPolicyFormRef) {
          this.$refs.standardPolicyFormRef.clearValidate();
        }
      });
    },
    addPeakHour() {
      this.standardPolicyForm.peakHours.push({ start: "08:00", end: "12:00" });
    },
    removePeakHour(index) {
      this.standardPolicyForm.peakHours.splice(index, 1);
    },
    addPolicyPeakHour() {
      this.policyForm.peakHours.push({ start: "08:00", end: "12:00" });
    },
    removePolicyPeakHour(index) {
      this.policyForm.peakHours.splice(index, 1);
    },
    async saveStandardPolicy() {
      this.$refs.standardPolicyFormRef.validate(async (valid) => {
        if (valid) {
          try {
            // 构建规则定义
            const ruleDefinition = {
              type: "standard",
              basePrice: this.standardPolicyForm.normalPrice,
              peakPrice: this.standardPolicyForm.peakPrice,
              peakHours: this.standardPolicyForm.peakHours
            };
            
            // 构建请求数据
            const requestData = {
              adminId: this.currentAdminId,
              policyName: this.standardPolicyForm.policyName,
              applicableResource: "charging_pile",
              type: "standard",
              description: this.standardPolicyForm.description,
              ruleDefinition: JSON.stringify(ruleDefinition),
              status: "active"
            };
            
            // 调用API创建策略
            await createPriceStrategy(requestData);
            
            // 更新定价配置
            this.pricingConfig.normalPrice = this.standardPolicyForm.normalPrice;
            this.pricingConfig.peakPrice = this.standardPolicyForm.peakPrice;
            this.originalPricingConfig = {
              normalPrice: this.standardPolicyForm.normalPrice,
              peakPrice: this.standardPolicyForm.peakPrice
            };
            
            this.$message.success("策略创建成功");
            this.editStandardPolicyDialogVisible = false;
            
            // 重新获取策略列表
            await this.fetchPolicies();
          } catch (error) {
            console.error("保存策略失败:", error);
            // 检查是否是业务逻辑错误，如果是，拦截器已经显示了警告，这里不需要再显示
            let errorMessage = "";
            if (error?.response?.data?.msg) {
              errorMessage = error.response.data.msg;
            } else if (error?.response?.data?.message) {
              errorMessage = error.response.data.message;
            } else if (typeof error === 'string') {
              try {
                const match = error.match(/"msg":"([^"]+)"/);
                if (match) {
                  errorMessage = match[1];
                }
              } catch (e) {
                // 忽略解析错误
              }
            } else if (error?.message) {
              errorMessage = error.message;
            }
            
            const normalizedMsg = errorMessage ? errorMessage.trim() : "";
            const isBusinessError = normalizedMsg && (
              normalizedMsg.includes("已存在") || 
              normalizedMsg.includes("只能有一个") ||
              normalizedMsg.includes("该省市已存在") ||
              normalizedMsg.includes("该省市区已存在") ||
              normalizedMsg.includes("业务逻辑错误") ||
              normalizedMsg.includes("业务验证失败") ||
              normalizedMsg.includes("default类型的策略") ||
              normalizedMsg.includes("city类型的策略") ||
              normalizedMsg.includes("district类型的策略")
            );
            
            // 只有非业务逻辑错误才显示错误提示（业务逻辑错误已在拦截器中显示为警告）
            if (!isBusinessError) {
              this.$message.error("保存策略失败，请重试");
            }
          }
        }
      });
    }
  }
};
</script>

<style lang="scss" scoped>
.pricing-policy-container {
  padding: 20px;
  
  .filter-section {
    margin-bottom: 20px;
    padding: 16px;
    background: #f5f7fa;
    border-radius: 4px;
    
    .filter-form {
      margin: 0;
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

.rule-definition-content {
  width: 100%;
  
  .rule-details {
    .rule-item {
      display: flex;
      margin-bottom: 12px;
      padding: 8px;
      background: #f5f7fa;
      border-radius: 4px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .rule-item-label {
        font-weight: 600;
        color: #606266;
        min-width: 100px;
        margin-right: 12px;
      }
      
      .rule-item-value {
        color: #303133;
        flex: 1;
      }
    }
  }
  
  .rule-raw {
    pre {
      margin: 0;
      padding: 12px;
      background: #f5f7fa;
      border-radius: 4px;
      font-size: 12px;
      color: #606266;
      white-space: pre-wrap;
      word-break: break-all;
    }
  }
}
</style>

