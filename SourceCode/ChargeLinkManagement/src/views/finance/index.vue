<!-- @/views/finance/index.vue -->
<template>
  <div class="pricing-management-container">
    <!-- 顶部标题 -->
    <div class="header-section">
      <h2 class="page-title">区域充电定价管理</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        新增充电策略
      </el-button>
    </div>

    <!-- 充电策略 -->
    <ChargingPolicy ref="chargingPolicy" />
  </div>
</template>

<script>
import { Plus } from "@element-plus/icons-vue";
import ChargingPolicy from "@/views/finance/charging-policy.vue";

export default {
  name: "PricingManagement",
  components: {
    Plus,
    ChargingPolicy
  },
  methods: {
    handleAdd() {
      this.$refs.chargingPolicy?.handleAddPolicy();
    }
  }
};
</script>

<style lang="scss" scoped>
.pricing-management-container {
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

