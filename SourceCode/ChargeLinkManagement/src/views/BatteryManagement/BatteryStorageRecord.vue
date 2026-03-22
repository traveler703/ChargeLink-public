<template>
    <div class="battery-storage-container">
        <el-card shadow="never">
            <template #header>
                <div class="card-header">
                    <span>电池存放记录管理</span>
                    <div class="header-actions">
                        <el-button type="primary" @click="showAddDialog">新增存放记录</el-button>
                    </div>
                </div>
            </template>

            <!-- 搜索筛选区域 -->
            <div class="search-filter">
                <el-form :model="searchForm" label-width="80px">
                    <el-row :gutter="20">
                        <el-col :span="8">
                            <el-form-item label="电池ID">
                                <el-input v-model="searchForm.batteryId" placeholder="输入电池ID" clearable />
                            </el-form-item>
                        </el-col>
                        <el-col :span="8">
                            <el-form-item label="槽位ID">
                                <el-input v-model="searchForm.slotId" placeholder="输入槽位ID" clearable />
                            </el-form-item>
                        </el-col>
                        <el-col :span="8">
                            <el-form-item label="状态">
                                <el-select v-model="searchForm.status" placeholder="选择状态" clearable style="width: 100%">
                                    <el-option label="活跃" value="active" />
                                    <el-option label="已完成" value="completed" />
                                    <el-option label="全部" value="" />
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
            <el-table :data="storageRecords" style="width: 100%" v-loading="loading">
                <el-table-column prop="recordId" label="记录ID" width="120" />
                <el-table-column prop="batteryId" label="电池ID" width="120" />
                <el-table-column prop="slotId" label="槽位ID" width="120" />
                <el-table-column prop="storedTime" label="存放时间" width="210">
                    <template #default="{ row }">
                        {{ formatTime(row.storedTime) }}
                    </template>
                </el-table-column>
                <el-table-column prop="removedTime" label="取出时间" width="210">
                    <template #default="{ row }">
                        {{ row.removedTime ? formatTime(row.removedTime) : '-' }}
                    </template>
                </el-table-column>
                <el-table-column label="存放时长" width="150">
                    <template #default="{ row }">
                        {{ calculateDuration(row) }}
                    </template>
                </el-table-column>
                <el-table-column label="状态" width="140">
                    <template #default="{ row }">
                        <el-tag :type="getStatusType(row.removedTime)">
                            {{ getStatusText(row.removedTime) }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column label="操作" width="120" fixed="right">
                    <template #default="{ row }">
                        <el-button type="text" @click="viewDetail(row)">查看</el-button>
                        <el-button type="text" class="danger-btn" @click="deleteRecord(row)">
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
        <el-dialog v-model="recordDialogVisible" :title="editingRecord ? '编辑存放记录' : '新增存放记录'" width="500px">
            <el-form ref="recordFormRef" :model="recordForm" :rules="recordRules" label-width="100px">
                <el-form-item label="电池ID" prop="batteryId">
                    <el-input v-model.number="recordForm.batteryId" type="number" placeholder="请输入电池ID" />
                </el-form-item>

                <el-form-item label="槽位ID" prop="slotId">
                    <el-input v-model.number="recordForm.slotId" type="number" placeholder="请输入槽位ID" />
                </el-form-item>

                <el-form-item label="存放时间" prop="storedTime">
                    <el-date-picker v-model="recordForm.storedTime" type="datetime" placeholder="选择存放时间"
                        value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
                </el-form-item>
            </el-form>

            <template #footer>
                <span class="dialog-footer">
                    <el-button @click="recordDialogVisible = false">取消</el-button>
                    <el-button type="primary" @click="saveRecord">保存</el-button>
                </span>
            </template>
        </el-dialog>

        <!-- 详情对话框 -->
        <el-dialog v-model="detailDialogVisible" title="存放记录详情" width="600px">
            <el-descriptions :column="2" border>
                <el-descriptions-item label="记录ID">{{ currentRecord.recordId }}</el-descriptions-item>
                <el-descriptions-item label="电池ID">{{ currentRecord.batteryId }}</el-descriptions-item>
                <el-descriptions-item label="槽位ID">{{ currentRecord.slotId }}</el-descriptions-item>
                <el-descriptions-item label="存放时间">{{ formatTime(currentRecord.storedTime) }}</el-descriptions-item>
                <el-descriptions-item label="取出时间">
                    {{ currentRecord.removedTime ? formatTime(currentRecord.removedTime) : '未取出' }}
                </el-descriptions-item>
                <el-descriptions-item label="存放时长">
                    {{ calculateDuration(currentRecord) }}
                </el-descriptions-item>
                <el-descriptions-item label="状态">
                    <el-tag :type="getStatusType(currentRecord.removedTime)">
                        {{ getStatusText(currentRecord.removedTime) }}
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
import { Search } from "@element-plus/icons-vue";
import {
    getStorageRecordsByPage,
    storeBattery,
    updateStorageRecord,
    deleteStorageRecord
} from "@/api/batteryStorageRecord";

export default {
    name: "BatteryStorageRecord",
    components: {
        Search
    },
    data() {
        return {
            // 搜索表单
            searchForm: {
                batteryId: "",
                slotId: "",
                status: ""
            },

            // 表格数据
            storageRecords: [],
            loading: false,
            currentPage: 1,
            pageSize: 10,
            totalRecords: 0,

            // 对话框控制
            recordDialogVisible: false,
            detailDialogVisible: false,

            // 表单数据
            editingRecord: null,
            currentRecord: {},
            recordForm: {
                batteryId: "",
                slotId: "",
                storedTime: ""
            },

            // 表单验证规则
            recordRules: {
                batteryId: [
                    { required: true, message: "请输入电池ID", trigger: "blur" },
                    { type: "number", message: "电池ID必须为数字" }
                ],
                slotId: [
                    { required: true, message: "请输入槽位ID", trigger: "blur" },
                    { type: "number", message: "槽位ID必须为数字" }
                ],
                storedTime: [
                    { required: true, message: "请选择存放时间", trigger: "change" }
                ]
            }
        };
    },
    mounted() {
        this.fetchStorageRecords();
    },
    methods: {
        // 获取存放记录列表
        async fetchStorageRecords() {
            this.loading = true;
            try {
                const params = {
                    pageNum: this.currentPage,
                    pageSize: this.pageSize,
                    batteryId: this.searchForm.batteryId || undefined,
                    slotId: this.searchForm.slotId || undefined,
                    status: this.searchForm.status || undefined
                };

                const response = await getStorageRecordsByPage(params);

                if (response && response.data) {
                    this.storageRecords = response.data.list || [];
                    this.totalRecords = response.data.total || 0;
                }
            } catch (error) {
                console.error("获取存放记录失败:", error);
                this.$message.error("获取存放记录失败");
            } finally {
                this.loading = false;
            }
        },

        // 搜索
        handleSearch() {
            this.currentPage = 1;
            this.fetchStorageRecords();
        },

        // 重置搜索
        resetSearch() {
            this.searchForm = {
                batteryId: "",
                slotId: "",
                status: ""
            };
            this.currentPage = 1;
            this.fetchStorageRecords();
        },

        // 分页处理
        handleSizeChange(val) {
            this.pageSize = val;
            this.currentPage = 1;
            this.fetchStorageRecords();
        },

        handleCurrentChange(val) {
            this.currentPage = val;
            this.fetchStorageRecords();
        },

        // 状态显示
        getStatusText(removedTime) {
            return removedTime ? "已完成" : "活跃";
        },

        getStatusType(removedTime) {
            return removedTime ? "success" : "primary";
        },

        // 时间格式化
        formatTime(time) {
            if (!time) return "-";
            return new Date(time).toLocaleString();
        },

        // 计算存放时长（分钟）
        calculateDuration(record) {
            if (!record.removedTime) return "进行中";

            const start = new Date(record.storedTime);
            const end = new Date(record.removedTime);
            const duration = end - start;

            const minutes = Math.floor(duration / (1000 * 60));
            const hours = Math.floor(minutes / 60);
            const remainingMinutes = minutes % 60;

            if (hours > 0) {
                return `${hours}小时${remainingMinutes}分钟`;
            } else {
                return `${minutes}分钟`;
            }
        },

        // 显示新增对话框
        showAddDialog() {
            this.editingRecord = null;
            this.recordForm = {
                batteryId: "",
                slotId: "",
                storedTime: ""
            };
            this.recordDialogVisible = true;
            this.$nextTick(() => {
                this.$refs.recordFormRef?.clearValidate();
            });
        },

        // 查看详情
        viewDetail(record) {
            this.currentRecord = { ...record };
            this.detailDialogVisible = true;
        },

        // 编辑记录
        editRecord(record) {
            this.editingRecord = record;
            this.recordForm = {
                batteryId: record.batteryId,
                slotId: record.slotId,
                storedTime: this.formatTimeForPicker(record.storedTime)
            };
            this.recordDialogVisible = true;
            this.detailDialogVisible = false;
        },

        // 删除记录
        deleteRecord(record) {
            this.$confirm(`确定要删除记录"${record.recordId}"吗？`, "提示", {
                confirmButtonText: "确定",
                cancelButtonText: "取消",
                type: "warning"
            }).then(async () => {
                try {
                    await deleteStorageRecord(record.recordId);
                    this.$message.success("记录删除成功");
                    this.fetchStorageRecords();
                } catch (error) {
                    this.$message.error("删除记录失败");
                }
            }).catch(() => {
                this.$message.info("已取消删除");
            });
        },

        // 保存记录
        async saveRecord() {
            this.$refs.recordFormRef.validate(async (valid) => {
                if (valid) {
                    try {
                        if (this.editingRecord) {
                            // 编辑记录
                            await updateStorageRecord(this.editingRecord.recordId, this.recordForm);
                            this.$message.success("记录更新成功");
                        } else {
                            // 新增记录
                            await storeBattery(this.recordForm.slotId, this.recordForm.batteryId);
                            this.$message.success("记录添加成功");
                        }
                        this.recordDialogVisible = false;
                        this.fetchStorageRecords();
                    } catch (error) {
                        this.$message.error(this.editingRecord ? "更新记录失败" : "添加记录失败");
                    }
                }
            });
        },

        // 时间格式化用于日期选择器
        formatTimeForPicker(time) {
            if (!time) return "";
            return new Date(time).toISOString().slice(0, 19).replace("T", " ");
        }
    }
};
</script>

<style lang="scss" scoped>
.battery-storage-container {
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

    .pagination-container {
        margin-top: 20px;
        text-align: right;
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