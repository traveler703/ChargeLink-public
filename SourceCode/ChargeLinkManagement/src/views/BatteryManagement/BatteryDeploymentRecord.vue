<template>
    <div class="battery-deployment-container">
        <el-card shadow="never">
            <template #header>
                <div class="card-header">
                    <span>电池部署记录管理</span>
                    <div class="header-actions">
                        <el-button type="primary" @click="showAddDialog">新增部署记录</el-button>
                    </div>
                </div>
            </template>

            <!-- 搜索筛选区域 -->
            <div class="search-filter">
                <el-form :model="searchForm" label-width="100px">
                    <el-row :gutter="20">
                        <el-col :span="8">
                            <el-form-item label="电池ID">
                                <el-input v-model="searchForm.batteryId" placeholder="输入电池ID" clearable />
                            </el-form-item>
                        </el-col>
                        <el-col :span="8">
                            <el-form-item label="事件类型">
                                <el-select v-model="searchForm.eventType" placeholder="选择事件类型" clearable
                                    style="width: 100%">
                                    <el-option label="入库" value="stockin" />
                                    <el-option label="取出出库" value="withdraw" />
                                    <el-option label="电池入柜" value="swapin" />
                                    <el-option label="电池出柜" value="swapout" />
                                    <el-option label="用户换电" value="swap" />
                                    <el-option label="调度转移" value="relocate" />
                                    <el-option label="送修" value="maintenance" />
                                </el-select>
                            </el-form-item>
                        </el-col>
                        <el-col :span="8">
                            <el-form-item label="操作者类型">
                                <el-select v-model="searchForm.operatorType" placeholder="选择操作者类型" clearable
                                    style="width: 100%">
                                    <el-option label="系统" value="SYSTEM" />
                                    <el-option label="用户" value="USER" />
                                    <el-option label="员工" value="STAFF" />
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
            <el-table :data="deploymentRecords" style="width: 100%" v-loading="loading">
                <el-table-column prop="recordId" label="记录ID" width="100" />
                <el-table-column prop="batteryId" label="电池ID" width="100" />
                <el-table-column prop="eventType" label="事件类型" width="120">
                    <template #default="{ row }">
                        <el-tag :type="getEventTypeTagType(row.eventType)">
                            {{ getEventTypeText(row.eventType) }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column label="状态变更" width="240">
                    <template #default="{ row }">
                        <div class="status-change">
                            <el-tag :type="getStatusTagType(row.fromStatus)" class="from-status">{{
                                getStatusText(row.fromStatus) }}</el-tag>
                            <span class="arrow">→</span>
                            <el-tag :type="getStatusTagType(row.toStatus)" class="to-status">{{
                                getStatusText(row.toStatus) }}</el-tag>
                        </div>
                    </template>
                </el-table-column>
                <el-table-column prop="eventTime" label="事件时间" width="200">
                    <template #default="{ row }">
                        {{ formatTime(row.eventTime) }}
                    </template>
                </el-table-column>
                <el-table-column label="操作者" width="160">
                    <template #default="{ row }">
                        {{ getOperatorTypeText(row.operatorType) }} ({{ row.operatorId }})
                    </template>
                </el-table-column>
                <el-table-column prop="notes" label="备注" show-overflow-tooltip />
                <el-table-column label="操作" width="160" fixed="right">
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

        <!-- 新增对话框 -->
        <el-dialog v-model="recordDialogVisible" :title="'新增部署记录'" width="600px">
            <el-form ref="recordFormRef" :model="recordForm" :rules="recordRules" label-width="120px">
                <el-form-item label="电池ID" prop="batteryId">
                    <el-input v-model.number="recordForm.batteryId" type="number" placeholder="请输入电池ID" />
                </el-form-item>

                <el-form-item label="事件类型" prop="eventType">
                    <el-select v-model="recordForm.eventType" placeholder="请选择事件类型" style="width: 100%">
                        <el-option label="入库" value="stockin" />
                        <el-option label="取出出库" value="withdraw" />
                        <el-option label="电池入柜" value="swapin" />
                        <el-option label="电池出柜" value="swapout" />
                        <el-option label="用户换电" value="swap" />
                        <el-option label="调度转移" value="relocate" />
                        <el-option label="送修" value="maintenance" />
                    </el-select>
                </el-form-item>

                <el-form-item label="原状态" prop="fromStatus">
                    <el-select v-model="recordForm.fromStatus" placeholder="请选择原状态" style="width: 100%">
                        <el-option label="尚未入库" value="not_in_stock" />
                        <el-option label="在库" value="in_stock" />
                        <el-option label="在柜" value="in_cabinet" />
                        <el-option label="使用中" value="in_use" />
                        <el-option label="充电中" value="charging" />
                        <el-option label="已退役" value="retired" />
                        <el-option label="维修中" value="maintenance" />
                    </el-select>
                </el-form-item>

                <el-form-item label="目标状态" prop="toStatus">
                    <el-select v-model="recordForm.toStatus" placeholder="请选择目标状态" style="width: 100%">
                        <el-option label="尚未入库" value="not_in_stock" />
                        <el-option label="在库" value="in_stock" />
                        <el-option label="在柜" value="in_cabinet" />
                        <el-option label="使用中" value="in_use" />
                        <el-option label="充电中" value="charging" />
                        <el-option label="已退役" value="retired" />
                        <el-option label="维修中" value="maintenance" />
                    </el-select>
                </el-form-item>

                <el-form-item label="操作者类型" prop="operatorType">
                    <el-select v-model="recordForm.operatorType" placeholder="请选择操作者类型" style="width: 100%">
                        <el-option label="系统" value="SYSTEM" />
                        <el-option label="用户" value="USER" />
                        <el-option label="员工" value="STAFF" />
                    </el-select>
                </el-form-item>

                <el-form-item label="操作者ID" prop="operatorId">
                    <el-input v-model.number="recordForm.operatorId" type="number" placeholder="请输入操作者ID" />
                </el-form-item>

                <el-form-item label="事件时间" prop="eventTime">
                    <el-date-picker v-model="recordForm.eventTime" type="datetime" placeholder="选择事件时间"
                        value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
                </el-form-item>

                <el-form-item label="备注">
                    <el-input v-model="recordForm.notes" type="textarea" :rows="3" placeholder="请输入备注信息" />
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
        <el-dialog v-model="detailDialogVisible" title="部署记录详情" width="700px">
            <el-descriptions :column="2" border>
                <el-descriptions-item label="记录ID">{{ currentRecord.recordId }}</el-descriptions-item>
                <el-descriptions-item label="电池ID">{{ currentRecord.batteryId }}</el-descriptions-item>
                <el-descriptions-item label="事件类型">
                    <el-tag :type="getEventTypeTagType(currentRecord.eventType)">
                        {{ getEventTypeText(currentRecord.eventType) }}
                    </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="状态变更">
                    <div class="status-change">
                        <el-tag :type="getStatusTagType(currentRecord.fromStatus)" class="from-status">{{
                            getStatusText(currentRecord.fromStatus)
                        }}</el-tag>
                        <span class="arrow">→</span>
                        <el-tag :type="getStatusTagType(currentRecord.toStatus)" class="to-status">{{
                            getStatusText(currentRecord.toStatus)
                            }}</el-tag>
                    </div>
                </el-descriptions-item>
                <el-descriptions-item label="事件时间">{{ formatTime(currentRecord.eventTime) }}</el-descriptions-item>
                <el-descriptions-item label="操作者">
                    {{ getOperatorTypeText(currentRecord.operatorType) }} ({{ currentRecord.operatorId }})
                </el-descriptions-item>
                <el-descriptions-item label="备注" :span="2">
                    {{ currentRecord.notes || '无' }}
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
    recordBatteryDeployment,
    deleteDeploymentRecord,
    getDeploymentRecordsByPage
} from "@/api/batteryDeploymentRecord";

export default {
    name: "BatteryDeploymentRecord",
    data() {
        return {
            // 搜索表单
            searchForm: {
                batteryId: "",
                eventType: "",
                operatorType: ""
            },

            // 表格数据
            deploymentRecords: [],
            loading: false,
            currentPage: 1,
            pageSize: 10,
            totalRecords: 0,

            // 对话框控制
            recordDialogVisible: false,
            detailDialogVisible: false,

            // 表单数据
            currentRecord: {},
            recordForm: {
                batteryId: "",
                eventType: "",
                fromStatus: "",
                toStatus: "",
                operatorType: "",
                operatorId: "",
                eventTime: "",
                notes: ""
            },
            quickRecordForm: {
                batteryId: "",
                eventType: "",
                fromStatus: "",
                toStatus: "",
                operatorType: "",
                operatorId: "",
                notes: ""
            },

            // 表单验证规则
            recordRules: {
                batteryId: [
                    { required: true, message: "请输入电池ID", trigger: "blur" },
                    { type: "number", message: "电池ID必须为数字" }
                ],
                eventType: [
                    { required: true, message: "请选择事件类型", trigger: "change" }
                ],
                fromStatus: [
                    { required: true, message: "请输入原状态", trigger: "blur" }
                ],
                toStatus: [
                    { required: true, message: "请输入目标状态", trigger: "blur" }
                ],
                operatorType: [
                    { required: true, message: "请选择操作者类型", trigger: "change" }
                ],
                operatorId: [
                    { required: true, message: "请输入操作者ID", trigger: "blur" },
                    { type: "number", message: "操作者ID必须为数字" }
                ]
            }
        };
    },
    mounted() {
        this.fetchDeploymentRecords();
    },
    methods: {
        // 获取部署记录列表
        // 获取部署记录列表
        async fetchDeploymentRecords() {
            this.loading = true;
            try {
                const response = await getDeploymentRecordsByPage({
                    pageNum: this.currentPage,
                    pageSize: this.pageSize,
                    batteryId: this.searchForm.batteryId || undefined,
                    eventType: this.searchForm.eventType || undefined,
                    operatorType: this.searchForm.operatorType || undefined
                });

                if (response && response.data) {
                    this.deploymentRecords = response.data.list || [];
                    this.totalRecords = response.data.total || 0;
                }
            } catch (error) {
                console.error("获取部署记录失败:", error);
                this.$message.error("获取部署记录失败");
            } finally {
                this.loading = false;
            }
        },

        // 搜索
        handleSearch() {
            this.currentPage = 1;
            this.fetchDeploymentRecords();
        },

        // 重置搜索
        resetSearch() {
            this.searchForm = {
                batteryId: "",
                eventType: "",
                operatorType: ""
            };
            this.currentPage = 1;
            this.fetchDeploymentRecords();
        },

        // 分页处理
        handleSizeChange(val) {
            this.pageSize = val;
            this.currentPage = 1;
            this.fetchDeploymentRecords();
        },

        handleCurrentChange(val) {
            this.currentPage = val;
            this.fetchDeploymentRecords();
        },

        // 事件类型显示
        getEventTypeText(eventType) {
            const types = {
                'stockin': '入库',
                'withdraw': '取出出库',
                'swapin': '电池入柜',
                'swapout': '电池出柜',
                'swap': '用户换电',
                'relocate': '调度转移',
                'maintenance': '送修'
            };
            return types[eventType] || eventType;
        },

        getEventTypeTagType(eventType) {
            const types = {
                'stockin': 'success',
                'withdraw': 'warning',
                'swapin': 'success',
                'swapout': 'success',
                'swap': 'primary',
                'relocate': 'info',
                'maintenance': 'danger'
            };
            return types[eventType] || 'info';
        },

        // 操作者类型显示
        getOperatorTypeText(operatorType) {
            if (!operatorType) return '-';
            const typeUpper = operatorType.toUpperCase();
            const types = {
                'SYSTEM': '系统',
                'USER': '用户',
                'STAFF': '员工',
                'OPERATOR': '员工',
                'MANAGER': '管理员'
            };
            // 先尝试大写匹配
            if (types[typeUpper]) {
                return types[typeUpper];
            }
            // 再尝试原始值匹配（处理小写）
            const typesLower = {
                'system': '系统',
                'user': '用户',
                'staff': '员工',
                'operator': '员工',
                'manager': '管理员'
            };
            return typesLower[operatorType.toLowerCase()] || operatorType;
        },

        // 时间格式化
        formatTime(time) {
            if (!time) return "-";
            const date = new Date(time);
            const year = date.getFullYear();
            const month = String(date.getMonth() + 1).padStart(2, '0');
            const day = String(date.getDate()).padStart(2, '0');
            const hours = String(date.getHours()).padStart(2, '0');
            const minutes = String(date.getMinutes()).padStart(2, '0');
            const seconds = String(date.getSeconds()).padStart(2, '0');
            return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
        },

        // 显示新增对话框
        showAddDialog() {
            this.recordForm = {
                batteryId: "",
                eventType: "",
                fromStatus: "",
                toStatus: "",
                operatorType: "",
                operatorId: "",
                eventTime: new Date().toLocaleString("sv-SE").replace("T", " ").slice(0, 19),
                notes: ""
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

        // 删除记录
        deleteRecord(record) {
            this.$confirm(`确定要删除记录"${record.recordId}"吗？`, "提示", {
                confirmButtonText: "确定",
                cancelButtonText: "取消",
                type: "warning"
            }).then(async () => {
                try {
                    await deleteDeploymentRecord(record.recordId);
                    this.$message.success("记录删除成功");
                    this.fetchDeploymentRecords();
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
                        await recordBatteryDeployment(
                            this.recordForm.batteryId,
                            this.recordForm.eventType,
                            this.recordForm.fromStatus,
                            this.recordForm.toStatus,
                            this.recordForm.operatorType,
                            this.recordForm.operatorId,
                            this.recordForm.notes
                        );
                        this.$message.success("记录添加成功");
                        this.recordDialogVisible = false;
                        this.fetchDeploymentRecords();
                    } catch (error) {
                        this.$message.error("添加记录失败");
                    }
                }
            });
        },

        // 获取电池状态的中文文本
        getStatusText(status) {
            const statusMap = {
                'not_in_stock': '尚未入库',
                'in_stock': '在库',
                'in_cabinet': '在柜',
                'in_use': '使用中',
                'charging': '充电中',
                'retired': '已退役',
                'maintenance': '维修中'
            };
            return statusMap[status] || status;
        },

        // 获取状态标签的类型
        getStatusTagType(status) {
            const types = {
                'not_in_stock': 'info',
                'in_stock': 'info',
                'in_cabinet': 'primary',
                'in_use': 'success',
                'charging': 'warning',
                'retired': 'danger',
                'maintenance': 'warning'
            };
            return types[status] || 'info';
        }
    }
};
</script>

<style lang="scss" scoped>
.battery-deployment-container {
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

    .status-change {
        display: flex;
        align-items: center;
        gap: 8px;

        .arrow {
            color: #909399;
            font-weight: bold;
        }

        :deep(.el-tag) {
            margin: 0;
        }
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