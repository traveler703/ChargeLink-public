<!-- @/views/user/index.vue -->
<template>
  <div class="user-management-container">
    <!-- 顶部标题 -->
    <div class="header-section">
      <h2 class="page-title">用户与订单管理</h2>
    </div>

    <!-- 标签页切换 -->
    <el-tabs v-model="activeTab" class="management-tabs">
      <el-tab-pane label="用户列表" name="userList">
        <!-- 用户列表搜索栏 -->
        <div class="user-list-search">
          <el-form :model="userSearchForm" label-width="80px">
            <el-row :gutter="20">
              <el-col :span="8">
                <el-form-item label="用户ID">
                  <el-input v-model="userSearchForm.userId" placeholder="输入用户ID" clearable />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="手机号">
                  <el-input v-model="userSearchForm.phone" placeholder="输入手机号" clearable />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="会员等级">
                  <el-select v-model="userSearchForm.level" placeholder="选择会员等级" clearable style="width: 100%">
                    <el-option label="一般用户" value="normal" />
                    <el-option label="会员" value="important" />
                    <el-option label="重要会员" value="vip" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row>
              <el-col :span="24" style="text-align: right; padding-top: 32px">
                <el-button type="primary" @click="handleUserSearch">搜索</el-button>
                <el-button @click="resetUserSearch">重置</el-button>
              </el-col>
            </el-row>
          </el-form>
        </div>

        <!-- 直接使用customer组件 -->
        <Customer :search-text="userSearchText" :level="userSearchForm.level" />
      </el-tab-pane>

      <el-tab-pane label="充电订单" name="chargingOrders">
        <!-- 充电订单搜索栏 -->
        <div class="user-list-search">
          <el-form :model="chargingOrderSearchForm" label-width="100px">
            <el-row :gutter="20">
              <el-col :span="8">
                <el-form-item label="订单ID">
                  <el-input v-model="chargingOrderSearchForm.orderId" placeholder="输入订单ID" clearable />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="用户ID">
                  <el-input v-model="chargingOrderSearchForm.userId" placeholder="输入用户ID" clearable />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="订单状态">
                  <el-select v-model="chargingOrderSearchForm.orderStatus" placeholder="选择订单状态" clearable style="width: 100%">
                    <el-option label="待支付" value="pending_payment" />
                    <el-option label="充电中" value="charging" />
                    <el-option label="已完成" value="completed" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row>
              <el-col :span="24" style="text-align: right; padding-top: 32px">
                <el-button type="primary" @click="handleChargingOrderSearch">搜索</el-button>
                <el-button @click="resetChargingOrderSearch">重置</el-button>
              </el-col>
            </el-row>
          </el-form>
        </div>

        <!-- 使用充电订单组件 -->
        <ChargingOrders ref="chargingOrders" :search-form="chargingOrderSearchForm" />
      </el-tab-pane>

      <el-tab-pane label="换电订单" name="batteryOrders">
        <!-- 换电订单搜索栏 -->
        <div class="user-list-search">
          <el-form :model="swapOrderSearchForm" label-width="100px">
            <el-row :gutter="20">
              <el-col :span="8">
                <el-form-item label="订单ID">
                  <el-input v-model="swapOrderSearchForm.orderId" placeholder="输入订单ID" clearable />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="用户ID">
                  <el-input v-model="swapOrderSearchForm.userId" placeholder="输入用户ID" clearable />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="订单状态">
                  <el-select v-model="swapOrderSearchForm.orderStatus" placeholder="选择订单状态" clearable style="width: 100%">
                    <el-option label="待支付" value="pending_payment" />
                    <el-option label="充电中" value="charging" />
                    <el-option label="已完成" value="completed" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row>
              <el-col :span="24" style="text-align: right; padding-top: 32px">
                <el-button type="primary" @click="handleSwapOrderSearch">搜索</el-button>
                <el-button @click="resetSwapOrderSearch">重置</el-button>
              </el-col>
            </el-row>
          </el-form>
        </div>

        <!-- 使用换电订单组件 -->
        <SwapOrders ref="swapOrders" :search-form="swapOrderSearchForm" />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
import Customer from "@/views/user/customer.vue";
import ChargingOrders from "@/views/user/charging-orders.vue";
import SwapOrders from "@/views/user/swap-orders.vue";

export default {
  name: "UserManagement",
  components: {
    Customer,
    ChargingOrders,
    SwapOrders
  },
  data() {
    return {
      userSearchText: "",
      userSearchForm: {
        userId: "",
        phone: "",
        level: ""
      },
      chargingOrderSearchForm: {
        orderId: "",
        userId: "",
        orderStatus: ""
      },
      swapOrderSearchForm: {
        orderId: "",
        userId: "",
        orderStatus: ""
      },
      activeTab: "userList"
    };
  },
  methods: {
    handleUserSearch() {
      // 优先使用ID或手机号进行精确搜索
      if (this.userSearchForm.userId) {
        this.userSearchText = this.userSearchForm.userId;
      } else if (this.userSearchForm.phone) {
        this.userSearchText = this.userSearchForm.phone;
      } else {
        // 如果没有ID和手机号，清空搜索文本（会显示全部列表或按等级筛选）
        this.userSearchText = "";
      }
      // level 通过 props 传递给 Customer 组件，会自动触发刷新
    },
    resetUserSearch() {
      this.userSearchForm = {
        userId: "",
        phone: "",
        level: ""
      };
      this.userSearchText = "";
    },
    handleChargingOrderSearch() {
      // 直接触发子组件的搜索方法
      if (this.$refs.chargingOrders) {
        this.$refs.chargingOrders.currentPage = 1;
        this.$refs.chargingOrders.fetchOrders();
      } else {
        // 如果ref还没准备好，等待一下
        this.$nextTick(() => {
          if (this.$refs.chargingOrders) {
            this.$refs.chargingOrders.currentPage = 1;
            this.$refs.chargingOrders.fetchOrders();
          }
        });
      }
    },
    resetChargingOrderSearch() {
      this.chargingOrderSearchForm = {
        orderId: "",
        userId: "",
        orderStatus: ""
      };
      // 重置后重新获取数据
      this.$nextTick(() => {
        this.$refs.chargingOrders?.fetchOrders?.();
      });
    },
    handleSwapOrderSearch() {
      // 直接触发子组件的搜索方法
      if (this.$refs.swapOrders) {
        this.$refs.swapOrders.currentPage = 1;
        this.$refs.swapOrders.fetchOrders();
      } else {
        // 如果ref还没准备好，等待一下
        this.$nextTick(() => {
          if (this.$refs.swapOrders) {
            this.$refs.swapOrders.currentPage = 1;
            this.$refs.swapOrders.fetchOrders();
          }
        });
      }
    },
    resetSwapOrderSearch() {
      this.swapOrderSearchForm = {
        orderId: "",
        userId: "",
        orderStatus: ""
      };
      // 重置后重新获取数据
      this.$nextTick(() => {
        if (this.$refs.swapOrders) {
          this.$refs.swapOrders.currentPage = 1;
          this.$refs.swapOrders.fetchOrders();
        }
      });
    }
  }
};
</script>

<style lang="scss" scoped>
.user-management-container {
  padding: 20px;
  background: #f0f2f5;
  min-height: 100vh;

  .header-section {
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

  .management-tabs {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);

    :deep(.el-tabs__header) {
      margin-bottom: 20px;
    }

    :deep(.el-tabs__nav-wrap::after) {
      background-color: transparent;
    }
  }

  .user-list-search {
    margin-bottom: 20px;
    background: #f5f7fa;
    padding: 20px;
    border-radius: 4px;
  }

  .placeholder-content {
    text-align: center;
    padding: 60px 20px;
    color: #909399;

    p {
      margin: 0;
      font-size: 16px;
    }
  }
}

// 全局样式调整
:deep(.el-tabs__item) {
  font-weight: 500;
  color: #606266;

  &.is-active {
    color: #409EFF;
    font-weight: 600;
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