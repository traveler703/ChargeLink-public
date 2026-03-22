<template>
  <div class="charging-orders-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>充电订单管理</span>
        </div>
      </template>
      
      <el-table 
        :data="filteredOrders" 
        style="width: 100%"
        row-key="orderId"
        v-loading="loading"
      >
        <el-table-column prop="orderId" label="订单ID" min-width="120">
          <template #default="{ row }">
            <span>订单#{{ row.orderId }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="userId" label="用户ID" width="100" />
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
        <el-table-column prop="totalAmount" label="总金额(元)" width="120" align="right">
          <template #default="{ row }">
            ¥{{ row.totalAmount?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column label="订单状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.orderStatus)">
              {{ getStatusText(row.orderStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="text" @click="viewOrderDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="totalOrders"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 订单详情对话框 -->
    <el-dialog 
      v-model="detailDialogVisible" 
      title="充电订单详情"
      width="800px"
    >
      <el-descriptions :column="2" border v-if="detailOrder">
        <el-descriptions-item label="订单ID">{{ detailOrder.orderId }}</el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ detailOrder.userId }}</el-descriptions-item>
        <el-descriptions-item label="充电桩ID">{{ detailOrder.pileId }}</el-descriptions-item>
        <el-descriptions-item label="定价策略ID">{{ detailOrder.policyId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="开始时间" :span="2">
          {{ formatDateTime(detailOrder.startTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="结束时间" :span="2">
          {{ formatDateTime(detailOrder.endTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="使用电量(kWh)">{{ detailOrder.powerUsed?.toFixed(2) || '0.00' }}</el-descriptions-item>
        <el-descriptions-item label="总金额(元)">¥{{ detailOrder.totalAmount?.toFixed(2) || '0.00' }}</el-descriptions-item>
        <el-descriptions-item label="订单状态" :span="2">
          <el-tag :type="getStatusType(detailOrder.orderStatus)">
            {{ getStatusText(detailOrder.orderStatus) }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { 
  getRechargeOrderList, 
  getRechargeOrderById,
  getUserRechargeOrders,
  getRechargeOrdersByStatus 
} from "@/api/user";

export default {
  name: "ChargingOrders",
  props: {
    searchForm: {
      type: Object,
      default: () => ({
        orderId: "",
        userId: "",
        orderStatus: ""
      })
    }
  },
  data() {
    return {
      currentPage: 1,
      pageSize: 10,
      totalOrders: 0,
      loading: false,
      orders: [],
      detailDialogVisible: false,
      detailOrder: null
    };
  },
  computed: {
    filteredOrders() {
      // 直接返回从API获取的订单列表（已根据筛选条件获取）
      return this.orders;
    }
  },
  mounted() {
    this.fetchOrders();
  },
  methods: {
    async fetchOrders() {
      this.loading = true;
      try {
        const { orderId, userId, orderStatus } = this.searchForm || {};
        let response;

        // 根据筛选条件选择API
        if (orderId) {
          // 根据订单ID获取单个订单
          response = await getRechargeOrderById(orderId);
          if (response && response.data) {
            this.orders = [response.data];
            this.totalOrders = 1;
          } else {
            this.orders = [];
            this.totalOrders = 0;
          }
        } else if (userId) {
          // 根据用户ID获取订单列表
          response = await getUserRechargeOrders(userId);
          if (response && response.data) {
            // API返回的是数组
            const allOrders = Array.isArray(response.data) ? response.data : [];
            // 如果还选择了状态，再进行前端过滤
            let filtered = allOrders;
            if (orderStatus) {
              filtered = allOrders.filter(order => order.orderStatus === orderStatus);
            }
            // 分页处理
            const start = (this.currentPage - 1) * this.pageSize;
            const end = start + this.pageSize;
            this.orders = filtered.slice(start, end);
            this.totalOrders = filtered.length;
          } else {
            this.orders = [];
            this.totalOrders = 0;
          }
        } else if (orderStatus) {
          // 根据状态获取订单列表
          response = await getRechargeOrdersByStatus(orderStatus, {
            currentPage: this.currentPage,
            pageSize: this.pageSize
          });
          if (response && response.data) {
            // API返回格式可能是 { list: [], total: 0 } 或直接是数组
            if (response.data.list) {
              this.orders = response.data.list || [];
              this.totalOrders = response.data.total || 0;
            } else if (Array.isArray(response.data)) {
              this.orders = response.data;
              this.totalOrders = response.data.length;
            } else {
              this.orders = [];
              this.totalOrders = 0;
            }
          } else {
            this.orders = [];
            this.totalOrders = 0;
          }
        } else {
          // 没有筛选条件，获取全部订单列表
          response = await getRechargeOrderList({
            currentPage: this.currentPage,
            pageSize: this.pageSize
          });
          if (response && response.data) {
            this.orders = response.data.list || [];
            this.totalOrders = response.data.total || 0;
          } else {
            this.orders = [];
            this.totalOrders = 0;
          }
        }
      } catch (error) {
        console.error("获取充电订单列表失败:", error);
        this.$message.error("获取充电订单列表失败");
        this.orders = [];
        this.totalOrders = 0;
      } finally {
        this.loading = false;
      }
    },
    handleSizeChange(val) {
      this.pageSize = val;
      this.currentPage = 1;
      this.fetchOrders();
    },
    handleCurrentChange(val) {
      this.currentPage = val;
      this.fetchOrders();
    },
    getStatusText(status) {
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
    getStatusType(status) {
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
    viewOrderDetail(order) {
      this.detailOrder = { ...order };
      this.detailDialogVisible = true;
    }
  }
};
</script>

<style lang="scss" scoped>
.charging-orders-container {
  padding: 20px;
  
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
