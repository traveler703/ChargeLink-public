<template>
    <div class="battery-type-container">
        <el-card shadow="never">
            <template #header>
                <div class="card-header">
                    <span>电池类型管理</span>
                    <div class="header-actions">
                        <el-button type="primary" @click="showAddDialog">新增电池类型</el-button>
                    </div>
                </div>
            </template>

            <!-- 搜索筛选区域 -->
            <div class="search-filter">
                <el-form :model="searchForm" label-width="100px">
                    <el-row :gutter="20">
                        <el-col :span="8">
                            <el-form-item label="类型名称">
                                <el-input v-model="searchForm.type" placeholder="输入电池类型名称" clearable />
                            </el-form-item>
                        </el-col>
                        <el-col :span="24" style="text-align: right; padding-top: 32px">
                            <el-button type="primary" @click="handleSearch">搜索</el-button>
                            <el-button @click="resetSearch">重置</el-button>
                        </el-col>
                    </el-row>
                </el-form>
            </div>

            <!-- 数据表格 -->
            <el-table :data="filteredBatteryTypes" style="width: 100%" v-loading="loading">
                <el-table-column prop="id" label="ID" width="100" />
                <el-table-column prop="type" label="电池类型名称" show-overflow-tooltip />
                <el-table-column label="操作" width="150" fixed="right">
                    <template #default="{ row }">
                        <el-button type="text" @click="viewDetail(row)">查看</el-button>
                        <el-button type="text" class="danger-btn" @click="deleteBatteryType(row)">
                            删除
                        </el-button>
                    </template>
                </el-table-column>
            </el-table>
        </el-card>

        <!-- 新增/编辑对话框 -->
        <el-dialog v-model="batteryTypeDialogVisible" :title="editingBatteryType ? '编辑电池类型' : '新增电池类型'" width="500px">
            <el-form ref="batteryTypeFormRef" :model="batteryTypeForm" :rules="batteryTypeRules" label-width="120px">
                <el-form-item label="电池类型名称" prop="type">
                    <el-input v-model="batteryTypeForm.type" placeholder="请输入电池类型名称，如：锂电池48V20Ah" />
                </el-form-item>
            </el-form>

            <template #footer>
                <span class="dialog-footer">
                    <el-button @click="batteryTypeDialogVisible = false">取消</el-button>
                    <el-button type="primary" @click="saveBatteryType">保存</el-button>
                </span>
            </template>
        </el-dialog>

        <!-- 详情对话框 -->
        <el-dialog v-model="detailDialogVisible" title="电池类型详情" width="500px">
            <el-descriptions :column="1" border>
                <el-descriptions-item label="ID">{{ currentBatteryType.id }}</el-descriptions-item>
                <el-descriptions-item label="电池类型名称">{{ currentBatteryType.type }}</el-descriptions-item>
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
    getAllBatteryTypes,
    addBatteryType,
    deleteBatteryType
} from "@/api/batteryType";

export default {
    name: "BatteryType",
    data() {
        return {
            // 搜索表单
            searchForm: {
                type: ""
            },

            // 表格数据
            batteryTypes: [],
            filteredBatteryTypes: [],
            loading: false,

            // 对话框控制
            batteryTypeDialogVisible: false,
            detailDialogVisible: false,

            // 表单数据
            editingBatteryType: null,
            currentBatteryType: {},
            batteryTypeForm: {
                type: ""
            },

            // 表单验证规则
            batteryTypeRules: {
                type: [
                    { required: true, message: "请输入电池类型名称", trigger: "blur" },
                    { min: 1, max: 50, message: "电池类型名称长度在 1 到 50 个字符", trigger: "blur" }
                ]
            }
        };
    },
    mounted() {
        this.fetchBatteryTypes();
    },
    methods: {
        // 获取电池类型列表
        async fetchBatteryTypes() {
            this.loading = true;
            try {
                const response = await getAllBatteryTypes();
                if (response && response.data) {
                    this.batteryTypes = response.data || [];
                    this.filteredBatteryTypes = this.batteryTypes;
                }
            } catch (error) {
                console.error("获取电池类型列表失败:", error);
                this.$message.error("获取电池类型列表失败");
            } finally {
                this.loading = false;
            }
        },

        // 搜索
        handleSearch() {
            const searchType = this.searchForm.type?.trim().toLowerCase() || "";
            if (!searchType) {
                this.filteredBatteryTypes = this.batteryTypes;
            } else {
                this.filteredBatteryTypes = this.batteryTypes.filter(item =>
                    item.type?.toLowerCase().includes(searchType)
                );
            }
        },

        // 重置搜索
        resetSearch() {
            this.searchForm = {
                type: ""
            };
            this.filteredBatteryTypes = this.batteryTypes;
        },

        // 显示新增对话框
        showAddDialog() {
            this.editingBatteryType = null;
            this.batteryTypeForm = {
                type: ""
            };
            this.batteryTypeDialogVisible = true;
            this.$nextTick(() => {
                this.$refs.batteryTypeFormRef?.clearValidate();
            });
        },

        // 查看详情
        viewDetail(batteryType) {
            this.currentBatteryType = { ...batteryType };
            this.detailDialogVisible = true;
        },

        // 删除电池类型
        deleteBatteryType(batteryType) {
            this.$confirm(`确定要删除电池类型"${batteryType.type}"吗？`, "提示", {
                confirmButtonText: "确定",
                cancelButtonText: "取消",
                type: "warning"
            }).then(async () => {
                try {
                    await deleteBatteryType(batteryType.id);
                    this.$message.success("电池类型删除成功");
                    this.fetchBatteryTypes();
                } catch (error) {
                    this.$message.error(error?.response?.data?.msg || "删除电池类型失败");
                }
            }).catch(() => {
                this.$message.info("已取消删除");
            });
        },

        // 保存电池类型
        async saveBatteryType() {
            this.$refs.batteryTypeFormRef.validate(async (valid) => {
                if (valid) {
                    try {
                        await addBatteryType(this.batteryTypeForm);
                        this.$message.success("电池类型添加成功");
                        this.batteryTypeDialogVisible = false;
                        this.fetchBatteryTypes();
                    } catch (error) {
                        this.$message.error(error?.response?.data?.msg || "添加电池类型失败");
                    }
                }
            });
        }
    }
};
</script>

<style lang="scss" scoped>
.battery-type-container {
    padding: 20px;

    .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        font-weight: bold;
    }

    .search-filter {
        margin-bottom: 20px;
        padding: 20px;
        background: #f8f9fa;
        border-radius: 4px;
    }

    .danger-btn {
        color: #f56c6c;

        &:hover {
            color: #f78989;
        }
    }
}

:deep(.el-descriptions) {
    margin-bottom: 20px;
}
</style>

