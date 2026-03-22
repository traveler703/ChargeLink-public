<template>
  <div class="customer-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
        </div>
      </template>
      
      <el-table 
        :data="filteredCustomers" 
        style="width: 100%"
        row-key="id"
        v-loading="loading"
      >
       <el-table-column prop="id" label="客户ID" min-width="120">
          <template #default="{ row }">
          <div class="customer-id">
  <span style="margin-left: 10px">ID: {{ row.id }}</span>
</div>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="用户昵称" width="120" />
        <el-table-column prop="phone" label="联系电话" width="150" />
        <el-table-column prop="email" label="邮箱" width="200" />
        <el-table-column label="会员等级" width="100">
          <template #default="{ row }">
            <el-tag :type="getLevelType(row.level)">
              {{ getLevelText(row.level) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="text" @click="viewCustomer(row)">查看</el-button>
            <el-button type="text" @click="editCustomer(row)">编辑</el-button>
            <el-button type="text" @click="deleteCustomer(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="totalCustomers"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 添加/编辑客户对话框 -->
    <el-dialog 
      v-model="customerDialogVisible" 
      :title="editingCustomer ? '编辑用户' : '添加用户'"
      width="600px"
    >
      <el-form
        ref="customerFormRef"
        :model="customerForm"
        :rules="editingCustomer ? editCustomerRules : customerRules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            
            <el-form-item label="用户姓名" prop="name">
              <el-input v-model="customerForm.name" />
            </el-form-item>
            
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="customerForm.phone" />
            </el-form-item>
            
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="customerForm.email" />
            </el-form-item>
          </el-col>
          
          <el-col :span="12">
            <!-- 会员等级只在添加用户时显示，编辑时不显示 -->
            <el-form-item v-if="!editingCustomer" label="会员等级" prop="level">
              <el-select v-model="customerForm.level" placeholder="请选择会员等级" style="width: 100%">
                <el-option label="普通用户" value="normal"></el-option>
                <el-option label="会员" value="important"></el-option>
                <el-option label="高级会员" value="vip"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="customerDialogVisible = false">取消</el-button>
          <el-button 
            type="primary" 
            @click="saveCustomer"
          >
            保存
          </el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 客户详情对话框 -->
    <el-dialog 
      v-model="detailDialogVisible" 
      title="用户详情"
      width="800px"
    >
      <el-row :gutter="20">
        <el-col :span="16">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="ID">{{ detailCustomer.id }}</el-descriptions-item>
            <el-descriptions-item label="用户姓名">{{ detailCustomer.name }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ detailCustomer.phone }}</el-descriptions-item>
            <el-descriptions-item label="邮箱">{{ detailCustomer.email }}</el-descriptions-item>
            <el-descriptions-item label="会员等级">
              <el-tag :type="getLevelType(detailCustomer.level)">
                {{ getLevelText(detailCustomer.level) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ detailCustomer.createTime }}</el-descriptions-item>
          </el-descriptions>
        </el-col>
        <el-col :span="8">
          <div class="customer-avatar-detail" :style="{ backgroundColor: getAvatarColor(detailCustomer.id) }">
            {{ detailCustomer.name ? detailCustomer.name.charAt(0).toUpperCase() : '' }}
          </div>
        </el-col>
      </el-row>
      
      <el-tabs v-model="activeTab" style="margin-top: 20px">
        <el-tab-pane label="充电记录" name="transactions">
          <el-table :data="customerTransactions" style="width: 100%" v-loading="transactionsLoading">
            <el-table-column prop="orderId" label="订单ID" width="120">
              <template #default="{ row }">
                订单#{{ row.orderId }}
              </template>
            </el-table-column>
            <el-table-column prop="pileId" label="充电桩ID" width="120" />
            <el-table-column prop="policyId" label="定价策略ID" width="120" />
            <el-table-column prop="startTime" label="开始时间" width="180">
              <template #default="{ row }">
                {{ formatDateTime(row.startTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="endTime" label="结束时间" width="180">
              <template #default="{ row }">
                {{ formatDateTime(row.endTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="powerUsed" label="用电量(kWh)" width="130" align="right">
              <template #default="{ row }">
                {{ row.powerUsed?.toFixed(2) || '0.00' }}
              </template>
            </el-table-column>
            <el-table-column prop="totalAmount" label="总金额(元)" width="120" align="right">
              <template #default="{ row }">
                ¥{{ row.totalAmount?.toFixed(2) || '0.00' }}
              </template>
            </el-table-column>
            <el-table-column label="订单状态" width="120">
              <template #default="{ row }">
                <el-tag :type="getTransactionStatusType(row.orderStatus)">
                  {{ getTransactionStatusText(row.orderStatus) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="换电记录" name="swapOrders">
          <el-table :data="customerSwapOrders" style="width: 100%" v-loading="swapOrdersLoading">
            <el-table-column prop="orderId" label="订单ID" width="120">
              <template #default="{ row }">
                订单#{{ row.orderId }}
              </template>
            </el-table-column>
            <el-table-column prop="batteryId" label="电池ID" width="120" />
            <el-table-column prop="policyId" label="定价策略ID" width="120" />
            <el-table-column prop="startTime" label="开始时间" width="180">
              <template #default="{ row }">
                {{ formatDateTime(row.startTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="endTime" label="结束时间" width="180">
              <template #default="{ row }">
                {{ formatDateTime(row.endTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="beginBatteryHealth" label="开始电池健康度(%)" width="150" align="right">
              <template #default="{ row }">
                {{ row.beginBatteryHealth?.toFixed(1) || '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="afterBatteryHealth" label="结束电池健康度(%)" width="150" align="right">
              <template #default="{ row }">
                {{ row.afterBatteryHealth?.toFixed(1) || '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="totalAmount" label="总金额(元)" width="120" align="right">
              <template #default="{ row }">
                ¥{{ row.totalAmount?.toFixed(2) || '0.00' }}
              </template>
            </el-table-column>
            <el-table-column label="订单状态" width="120">
              <template #default="{ row }">
                <el-tag :type="getSwapOrderStatusType(row.orderStatus)">
                  {{ getSwapOrderStatusText(row.orderStatus) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
          <el-button type="primary" @click="editCustomer(detailCustomer)">编辑</el-button>
        </span>
      </template>
    </el-dialog>
    
  </div>
</template>

<script>
import { Search } from "@element-plus/icons-vue";
import { 
  getUserList, 
  getUserById,
  getUserByPhone,
  getUserListByLevel,
  updateUserEmail, 
  updateUserNickname, 
  updateUserPhoneNumber,
  getUserRechargeOrders,
  getUserSwapOrders
} from "@/api/user";

export default {
  name: "Customer",
  components: {
    Search
  },
  props: {
    searchText: {
      type: String,
      default: ""
    },
    level: {
      type: String,
      default: ""
    }
  },
  watch: {
    searchText: {
      handler(newVal) {
        this.handleSearch();
      },
      immediate: false
    },
    level: {
      handler(newVal) {
        // 当level变化时，如果不是精确搜索模式，重新获取列表
        if (!this.isSearching) {
          this.fetchCustomers();
        }
      },
      immediate: false
    }
  },
  data() {
    return {
      currentPage: 1,
      pageSize: 10,
      totalCustomers: 0,
      loading: false,
      customerDialogVisible: false,
      detailDialogVisible: false,
      activeTab: "transactions",
      editingCustomer: null,
      customers: [],
      searchResults: [],
      isSearching: false,
      transactionsLoading: false,
      swapOrdersLoading: false,
      regionOptions: [
        {
          value: "北京市",
          label: "北京市",
          children: [
            {
              value: "北京市",
              label: "北京市",
              children: [
                { value: "东城区", label: "东城区" },
                { value: "西城区", label: "西城区" },
                { value: "朝阳区", label: "朝阳区" },
                { value: "海淀区", label: "海淀区" },
                { value: "大兴区", label: "大兴区" }
              ]
            }
          ]
        },
        {
          value: "广东省",
          label: "广东省",
          children: [
            {
              value: "深圳市",
              label: "深圳市",
              children: [
                { value: "南山区", label: "南山区" },
                { value: "福田区", label: "福田区" },
                { value: "宝安区", label: "宝安区" }
              ]
            },
            {
              value: "广州市",
              label: "广州市",
              children: [
                { value: "天河区", label: "天河区" },
                { value: "越秀区", label: "越秀区" }
              ]
            }
          ]
        }
      ],
      customerForm: {
        name: "",
        phone: "",
        email: "",
        level: "normal",
        region: [],
        address: ""
      },
      detailCustomer: {},
      customerRules: {
        name: [
          { required: true, message: "请输入用户姓名", trigger: "blur" }
        ],
        phone: [
          { required: true, message: "请输入联系电话", trigger: "blur" }
        ],
        email: [
          { type: "email", message: "请输入正确的邮箱地址", trigger: "blur" }
        ],
        level: [
          { required: true, message: "请选择客户等级", trigger: "change" }
        ]
      },
      // 编辑用户时的表单验证规则（不包含会员等级）
      editCustomerRules: {
        name: [
          { required: true, message: "请输入用户姓名", trigger: "blur" }
        ],
        phone: [
          { required: true, message: "请输入联系电话", trigger: "blur" }
        ],
        email: [
          { type: "email", message: "请输入正确的邮箱地址", trigger: "blur" }
        ]
      },
      customerTransactions: [],
      customerSwapOrders: []
    };
  },
  computed: {
    filteredCustomers() {
      // 如果正在搜索，返回搜索结果；否则返回正常列表
      if (this.isSearching) {
        return this.searchResults;
      }
      return this.customers;
    }
  },
  mounted() {
    this.fetchCustomers();
  },
  methods: {
    async fetchCustomers() {
      this.loading = true;
      try {
        let response;
        // 如果指定了会员等级，使用按等级查询的API
        if (this.level) {
          response = await getUserListByLevel(this.level, {
            currentPage: this.currentPage,
            pageSize: this.pageSize
          });
        } else {
          response = await getUserList({
            currentPage: this.currentPage,
            pageSize: this.pageSize
          });
        }
        
        if (response && response.data) {
          // 处理字段名映射：如果后端返回nickname，映射为name
          const customers = (response.data.list || []).map(customer => ({
            ...customer,
            name: customer.name || customer.nickname || ''
          }));
          this.customers = customers;
          this.totalCustomers = response.data.total || 0;
        }
      } catch (error) {
        console.error("获取用户列表失败:", error);
        this.$message.error("获取用户列表失败");
      } finally {
        this.loading = false;
      }
    },
    handleSizeChange(val) {
      this.pageSize = val;
      this.currentPage = 1;
      this.fetchCustomers();
    },
    handleCurrentChange(val) {
      this.currentPage = val;
      this.fetchCustomers();
    },
    getLevelText(level) {
      const levelMap = {
        "normal": "一般用户",
        "important": "会员",
        "vip": "重要会员"
      };
      return levelMap[level] || level;
    },
    getLevelType(level) {
      const typeMap = {
        "normal": "info",
        "important": "warning",
        "vip": "success"
      };
      return typeMap[level] || "info";
    },
    getTransactionStatusText(status) {
      const statusMap = {
        "pending_payment": "待支付",
        "paid": "已支付",
        "charging": "充电中",
        "completed": "已完成",
        "cancelled": "已取消",
        "refunded": "已退款"
      };
      return statusMap[status] || status;
    },
    getTransactionStatusType(status) {
      const typeMap = {
        "pending_payment": "warning",
        "paid": "info",
        "charging": "primary",
        "completed": "success",
        "cancelled": "danger",
        "refunded": "info"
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
    getRegionText(region) {
      return region ? region.join(" - ") : "";
    },
    getAvatarColor(id) {
      const colors = ["#409EFF", "#67C23A", "#E6A23C", "#F56C6C", "#909399"];
      // 将 ID 转换为字符串以便计算 hash
      const idStr = String(id);
      let hash = 0;
      for (let i = 0; i < idStr.length; i++) {
        hash = idStr.charCodeAt(i) + ((hash << 5) - hash);
      }
      const index = Math.abs(hash) % colors.length;
      return colors[index];
    },
    showAddCustomerDialog() {
      this.editingCustomer = null;
      this.customerForm = {
        name: "",
        phone: "",
        email: "",
        level: "normal",
        region: [],
        address: ""
      };
      this.customerDialogVisible = true;
      this.$nextTick(() => {
        this.$refs.customerFormRef.resetFields();
      });
    },
    editCustomer(customer) {
      this.editingCustomer = { ...customer };
      // 确保name字段存在（处理nickname字段映射）
      this.customerForm = {
        ...customer,
        name: customer.name || customer.nickname || ''
      };
      this.customerDialogVisible = true;
      this.detailDialogVisible = false;
    },
    async viewCustomer(customer) {
      this.detailCustomer = { ...customer };
      this.detailDialogVisible = true;
      // 加载充电记录和换电记录
      await Promise.all([
        this.fetchCustomerTransactions(customer.id),
        this.fetchCustomerSwapOrders(customer.id)
      ]);
    },
    async fetchCustomerTransactions(userId) {
      this.transactionsLoading = true;
      try {
        const response = await getUserRechargeOrders(userId);
        if (response && response.data) {
          // API返回格式: { code: 200, msg: "...", data: [...] }
          // response.data 是数组
          this.customerTransactions = Array.isArray(response.data) ? response.data : [];
        } else {
          this.customerTransactions = [];
        }
      } catch (error) {
        console.error("获取充电记录失败:", error);
        this.$message.error("获取充电记录失败");
        this.customerTransactions = [];
      } finally {
        this.transactionsLoading = false;
      }
    },
    async fetchCustomerSwapOrders(userId) {
      this.swapOrdersLoading = true;
      try {
        const response = await getUserSwapOrders(userId);
        if (response && response.data) {
          // API返回格式: { code: 200, msg: "...", data: [...] }
          // response.data 是数组
          this.customerSwapOrders = Array.isArray(response.data) ? response.data : [];
        } else {
          this.customerSwapOrders = [];
        }
      } catch (error) {
        console.error("获取换电记录失败:", error);
        this.$message.error("获取换电记录失败");
        this.customerSwapOrders = [];
      } finally {
        this.swapOrdersLoading = false;
      }
    },
    getSwapOrderStatusText(status) {
      const statusMap = {
        "pending_payment": "待支付",
        "paid": "已支付",
        "charging": "充电中",
        "completed": "已完成",
        "cancelled": "已取消",
        "refunded": "已退款"
      };
      return statusMap[status] || status;
    },
    getSwapOrderStatusType(status) {
      const typeMap = {
         "pending_payment": "warning",
        "paid": "info",
        "charging": "primary",
        "completed": "success",
        "cancelled": "danger",
        "refunded": "info"
      };
      return typeMap[status] || "info";
    },
    deleteCustomer(customer) {
      this.$confirm(`确定要删除客户"${customer.name}"吗？`, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(() => {
        // TODO: 调用删除 API
        // 删除成功后重新获取数据
        this.fetchCustomers();
        this.$message.success("客户删除成功");
      }).catch(() => {
        this.$message.info("已取消删除");
      });
    },
    async saveCustomer() {
      this.$refs.customerFormRef.validate(async (valid) => {
        if (valid) {
          if (this.editingCustomer) {
            // 编辑客户 - 调用更新 API
            const userId = this.editingCustomer.id;
            const promises = [];
            const updates = [];

            // 检查哪些字段发生了变化，只更新变化的字段
            const originalName = this.editingCustomer.name || this.editingCustomer.nickname || '';
            if (this.customerForm.name !== originalName) {
              promises.push(updateUserNickname(userId, this.customerForm.name));
              updates.push("昵称");
            }
            
            if (this.customerForm.email !== this.editingCustomer.email) {
              promises.push(updateUserEmail(userId, this.customerForm.email));
              updates.push("邮箱");
            }
            
            if (this.customerForm.phone !== this.editingCustomer.phone) {
              promises.push(updateUserPhoneNumber(userId, this.customerForm.phone));
              updates.push("联系电话");
            }

            if (promises.length === 0) {
              this.$message.info("未检测到任何更改");
              return;
            }

            try {
              // 并行执行所有更新请求
              await Promise.all(promises);
              this.$message.success(`用户信息更新成功（${updates.join("、")}）`);
              this.customerDialogVisible = false;
              // 重新获取数据
              await this.fetchCustomers();
            } catch (error) {
              console.error("更新用户信息失败:", error);
              this.$message.error("更新用户信息失败，请重试");
            }
          } else {
            // 添加客户
            // TODO: 调用添加 API（如果需要的话）
            this.$message.success("客户添加成功");
            this.customerDialogVisible = false;
            // 重新获取数据
            await this.fetchCustomers();
          }
        }
      });
    },
    async handleSearch() {
      // 如果搜索文本为空，重置为正常列表（可能会按等级筛选）
      const searchValue = this.searchText ? this.searchText.trim() : '';
      if (!searchValue) {
        this.isSearching = false;
        this.searchResults = [];
        this.currentPage = 1; // 重置分页
        await this.fetchCustomers();
        return;
      }
      
      // 精确搜索时，不应用等级筛选
      // 判断是纯数字（可能是ID）还是手机号（11位数字）
      const isNumeric = /^\d+$/.test(searchValue);
      
      if (isNumeric) {
        // 如果是11位数字，优先按手机号搜索；否则按ID搜索
        if (searchValue.length === 11) {
          await this.searchByPhone(searchValue);
        } else {
          await this.searchById(searchValue);
        }
      } else {
        // 非数字输入，按手机号搜索（可能包含特殊字符）
        await this.searchByPhone(searchValue);
      }
    },
    async searchById(userId) {
      this.loading = true;
      this.isSearching = true;
      try {
        const response = await getUserById(userId);
        if (response && response.data) {
          const user = {
            ...response.data,
            name: response.data.name || response.data.nickname || ''
          };
          this.searchResults = [user];
          this.totalCustomers = 1;
        } else {
          this.searchResults = [];
          this.totalCustomers = 0;
        }
      } catch (error) {
        console.error("根据ID搜索用户失败:", error);
        this.$message.warning("未找到该用户");
        this.searchResults = [];
        this.totalCustomers = 0;
      } finally {
        this.loading = false;
      }
    },
    async searchByPhone(phone) {
      this.loading = true;
      this.isSearching = true;
      try {
        const response = await getUserByPhone(phone);
        if (response && response.data) {
          const user = {
            ...response.data,
            name: response.data.name || response.data.nickname || ''
          };
          this.searchResults = [user];
          this.totalCustomers = 1;
        } else {
          this.searchResults = [];
          this.totalCustomers = 0;
        }
      } catch (error) {
        console.error("根据手机号搜索用户失败:", error);
        this.$message.warning("未找到该用户");
        this.searchResults = [];
        this.totalCustomers = 0;
      } finally {
        this.loading = false;
      }
    }
  }
};
</script>

<style lang="scss" scoped>
.customer-container {
  padding: 20px;
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-weight: bold;
  }
  
  .customer-name {
    display: flex;
    align-items: center;
  }
  
  .customer-avatar-detail {
    width: 100px;
    height: 100px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 40px;
    color: white;
    margin: 0 auto;
  }
  
  .pagination-container {
    margin-top: 20px;
    text-align: right;
  }
}
</style>