<template>
    <div class="order-management-container">
        <el-card shadow="never">
            <template #header>
                <div class="card-header">
                    <span>工单管理</span>
                    <div class="header-actions">
                        <el-button type="primary" @click="showAddDialog">新增工单</el-button>
                        <el-button @click="exportData">导出数据</el-button>
                    </div>
                </div>
            </template>

            <el-tabs v-model="activeTab" @tab-click="handleTabClick">
                <el-tab-pane label="待处理" name="pending">
                    <div class="search-filter">
                        <el-form :model="searchForm" label-width="80px">
                            <el-row :gutter="20">
                                <el-col :span="6">
                                    <el-form-item label="工单标题">
                                        <el-input v-model="searchForm.title" placeholder="输入工单标题搜索" clearable @input="handleSearch" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="6">
                                    <el-form-item label="站点ID">
                                        <el-input v-model="searchForm.stationId" placeholder="输入站点ID" clearable @input="handleSearch" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="6">
                                    <el-form-item label="运维人员">
                                        <el-input v-model="searchForm.staffId" placeholder="输入运维人员ID" clearable @input="handleSearch" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="6">
                                    <el-form-item label="状态">
                                        <el-select v-model="searchForm.status" placeholder="选择状态" clearable style="width: 100%" @change="handleSearch">
                                            <el-option label="待分配" value="pending" />
                                            <el-option label="已分配" value="assigned" />
                                            <el-option label="进行中" value="in_progress" />
                                            <el-option label="已完成" value="completed" />
                                        </el-select>
                                    </el-form-item>
                                </el-col>
                            </el-row>
                        </el-form>
                    </div>

                    <el-table :data="pendingOrders" style="width: 100%" v-loading="loading" @sort-change="handleSortChange" :default-sort="{ prop: 'workOrderId', order: 'ascending' }">
                        <el-table-column prop="workOrderId" label="工单ID" width="100" sortable />
                        <el-table-column prop="title" label="工单标题" width="200" show-overflow-tooltip />
                        <el-table-column prop="orderType" label="工单类型" width="120">
                            <template #default="{ row }">
                                <el-tag :type="getOrderTypeTagType(row.orderType)">
                                    {{ getOrderTypeText(row.orderType) }}
                                </el-tag>
                            </template>
                        </el-table-column>
                        <el-table-column prop="status" label="状态" width="120">
                            <template #default="{ row }">
                                <el-tag :type="getStatusTagType(row.status)">
                                    {{ getStatusText(row.status) }}
                                </el-tag>
                            </template>
                        </el-table-column>
                        <el-table-column prop="staffId" label="运维人员ID" width="120" />
                        <!-- 新增字段列 -->
                        <el-table-column prop="stationId" label="站点ID" width="100" />
                        <el-table-column prop="deviceId" label="设备ID" width="100" />
                        <el-table-column prop="deviceType" label="设备类型" width="100">
                            <template #default="{ row }">
                                <el-tag v-if="row.deviceType" :type="getDeviceTypeTagType(row.deviceType)">
                                    {{ getDeviceTypeText(row.deviceType) }}
                                </el-tag>
                                <span v-else>-</span>
                            </template>
                        </el-table-column>
                        <el-table-column prop="deadline" label="截止时间" width="180" sortable>
                            <template #default="{ row }">
                                {{ formatDate(row.deadline) }}
                            </template>
                        </el-table-column>
                        <el-table-column prop="createdTime" label="创建时间" width="180" sortable>
                            <template #default="{ row }">
                                {{ formatDate(row.createdTime) }}
                            </template>
                        </el-table-column>
                        <el-table-column label="操作" width="200" fixed="right">
                            <template #default="{ row }">
                                <el-button type="text" @click="viewDetail(row)">查看详情</el-button>
                                <el-button type="text" @click="editOrder(row)">编辑</el-button>
                                <!-- <el-button v-if="row.status === 'pending'" type="text" @click="assignOrder(row)">分配</el-button>
                                <el-button v-if="row.status === 'assigned'" type="text" @click="startOrder(row)">开始</el-button>
                                <el-button v-if="row.status === 'in_progress'" type="text" @click="completeOrder(row)">完成</el-button>
                                <el-button type="text" class="danger-btn" @click="deleteOrder(row)">删除</el-button> -->
                            </template>
                        </el-table-column>
                    </el-table>

                    <div class="pagination-container">
                        <el-pagination
                            v-model:current-page="pagination.pageNum"
                            v-model:page-size="pagination.pageSize"
                            :page-sizes="[10, 20, 30, 50]"
                            :total="pagination.total"
                            layout="total, sizes, prev, pager, next, jumper"
                            @size-change="handleSizeChange"
                            @current-change="handleCurrentChange"
                        />
                    </div>
                </el-tab-pane>

                <el-tab-pane label="已处理" name="completed">
                    <el-table :data="completedOrders" style="width: 100%" v-loading="loading" :default-sort="{ prop: 'workOrderId', order: 'ascending' }">
                        <el-table-column prop="workOrderId" label="工单ID" width="100" sortable />
                        <el-table-column prop="title" label="工单标题" width="200" show-overflow-tooltip />
                        <el-table-column prop="orderType" label="工单类型" width="120">
                            <template #default="{ row }">
                                <el-tag :type="getOrderTypeTagType(row.orderType)">
                                    {{ getOrderTypeText(row.orderType) }}
                                </el-tag>
                            </template>
                        </el-table-column>
                        <el-table-column prop="status" label="状态" width="120">
                            <template #default="{ row }">
                                <el-tag :type="getStatusTagType(row.status)">
                                    {{ getStatusText(row.status) }}
                                </el-tag>
                            </template>
                        </el-table-column>
                        <el-table-column prop="staffId" label="运维人员ID" width="120" />
                        <!-- 新增字段列 -->
                        <el-table-column prop="stationId" label="站点ID" width="100" />
                        <el-table-column prop="deviceId" label="设备ID" width="100" />
                        <el-table-column prop="deviceType" label="设备类型" width="100">
                            <template #default="{ row }">
                                <el-tag v-if="row.deviceType" :type="getDeviceTypeTagType(row.deviceType)">
                                    {{ getDeviceTypeText(row.deviceType) }}
                                </el-tag>
                                <span v-else>-</span>
                            </template>
                        </el-table-column>
                        <el-table-column prop="deadline" label="截止时间" width="180" sortable>
                            <template #default="{ row }">
                                {{ formatDate(row.deadline) }}
                            </template>
                        </el-table-column>
                        <el-table-column prop="createdTime" label="创建时间" width="180" sortable>
                            <template #default="{ row }">
                                {{ formatDate(row.createdTime) }}
                            </template>
                        </el-table-column>
                        <el-table-column prop="lastUpdated" label="最后更新" width="180" sortable>
                            <template #default="{ row }">
                                {{ formatDate(row.lastUpdated) }}
                            </template>
                        </el-table-column>
                        <el-table-column label="操作" width="150" fixed="right">
                            <template #default="{ row }">
                                <el-button type="text" @click="viewDetail(row)">详细信息</el-button>
                                <el-button type="text" class="danger-btn" @click="deleteOrder(row)">删除</el-button>
                            </template>
                        </el-table-column>
                    </el-table>

                    <div class="pagination-container">
                        <el-pagination
                            v-model:current-page="pagination.pageNum"
                            v-model:page-size="pagination.pageSize"
                            :page-sizes="[10, 20, 30, 50]"
                            :total="pagination.total"
                            layout="total, sizes, prev, pager, next, jumper"
                            @size-change="handleSizeChange"
                            @current-change="handleCurrentChange"
                        />
                    </div>
                </el-tab-pane>
            </el-tabs>
        </el-card>

        <!-- 新增/编辑工单对话框 -->
        <el-dialog
            :title="dialogTitle"
            v-model="dialogVisible"
            width="600px"
            :before-close="handleDialogClose"
        >
            <el-form :model="orderForm" :rules="orderRules" ref="orderFormRef" label-width="100px">
                <el-form-item label="工单标题" prop="title">
                    <el-input v-model="orderForm.title" placeholder="请输入工单标题" />
                </el-form-item>
                <el-form-item label="工单类型" prop="orderType">
                    <el-select v-model="orderForm.orderType" placeholder="请选择工单类型" style="width: 100%">
                        <el-option label="维修" value="repair" />
                        <el-option label="巡检" value="inspection" />
                        <el-option label="维护" value="maintenance" />
                        <el-option label="其他" value="other" />
                    </el-select>
                </el-form-item>
                <el-form-item label="管理员ID" prop="adminId">
                    <el-input v-model="orderForm.adminId" placeholder="请输入管理员ID" />
                </el-form-item>
                <el-form-item label="站点ID" prop="stationId">
                    <el-input v-model="orderForm.stationId" placeholder="请输入站点ID" type="number" />
                </el-form-item>
                <el-form-item label="设备ID" prop="deviceId">
                    <el-input v-model="orderForm.deviceId" placeholder="请输入设备ID" type="number" />
                </el-form-item>
                <el-form-item label="设备类型" prop="deviceType">
                    <el-select v-model="orderForm.deviceType" placeholder="请选择设备类型" style="width: 100%">
                        <el-option label="充电桩" value="charger" />
                        <el-option label="电池柜" value="cabinet" />
                    </el-select>
                </el-form-item>
                <el-form-item label="截止时间" prop="deadline">
                    <el-date-picker
                        v-model="orderForm.deadline"
                        type="datetime"
                        placeholder="请选择截止时间"
                        style="width: 100%"
                        format="YYYY-MM-DD HH:mm:ss"
                        value-format="YYYY-MM-DD HH:mm:ss"
                    />
                </el-form-item>
                <el-form-item label="问题描述" prop="description">
                    <el-input
                        v-model="orderForm.description"
                        type="textarea"
                        :rows="3"
                        placeholder="请输入问题描述"
                    />
                </el-form-item>
            </el-form>
            <template #footer>
                <el-button @click="handleDialogClose">取消</el-button>
                <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
            </template>
        </el-dialog>

        <!-- 完成工单对话框 -->
        <el-dialog
            title="完成工单"
            v-model="completeDialogVisible"
            width="500px"
        >
            <el-form :model="completeForm" :rules="completeRules" ref="completeFormRef" label-width="100px">
                <el-form-item label="解决方案" prop="resolutionDetails">
                    <el-input
                        v-model="completeForm.resolutionDetails"
                        type="textarea"
                        :rows="3"
                        placeholder="请输入解决方案详情"
                    />
                </el-form-item>
            </el-form>
            <template #footer>
                <el-button @click="completeDialogVisible = false">取消</el-button>
                <el-button type="primary" @click="handleCompleteSubmit" :loading="submitting">确定</el-button>
            </template>
        </el-dialog>

        <!-- 工单详情对话框 -->
        <el-dialog
            title="工单详情"
            v-model="detailDialogVisible"
            width="700px"
        >
            <el-descriptions :column="2" border>
                <el-descriptions-item label="工单ID">{{ detailData.workOrderId || '-' }}</el-descriptions-item>
                <el-descriptions-item label="工单标题">{{ detailData.title || '-' }}</el-descriptions-item>
                <el-descriptions-item label="工单类型">
                    <el-tag :type="getOrderTypeTagType(detailData.orderType)">
                        {{ getOrderTypeText(detailData.orderType) }}
                    </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="状态">
                    <el-tag :type="getStatusTagType(detailData.status)">
                        {{ getStatusText(detailData.status) }}
                    </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="运维人员ID">{{ detailData.staffId || '-' }}</el-descriptions-item>
                <el-descriptions-item label="管理员ID">{{ detailData.adminId || '-' }}</el-descriptions-item>
                <el-descriptions-item label="站点ID">{{ detailData.stationId || '-' }}</el-descriptions-item>
                <el-descriptions-item label="设备ID">{{ detailData.deviceId || '-' }}</el-descriptions-item>
                <el-descriptions-item label="设备类型">
                    <el-tag v-if="detailData.deviceType" :type="getDeviceTypeTagType(detailData.deviceType)">
                        {{ getDeviceTypeText(detailData.deviceType) }}
                    </el-tag>
                    <span v-else>-</span>
                </el-descriptions-item>
                <el-descriptions-item label="截止时间" :span="2">
                    {{ formatDate(detailData.deadline) }}
                </el-descriptions-item>
                <el-descriptions-item label="创建时间" :span="2">
                    {{ formatDate(detailData.createdTime) }}
                </el-descriptions-item>
                <el-descriptions-item label="最后更新时间" :span="2">
                    {{ formatDate(detailData.lastUpdated) }}
                </el-descriptions-item>
                <el-descriptions-item label="问题描述" :span="2">
                    <div style="min-height: 60px; padding: 8px; background: #f5f7fa; border-radius: 4px;">
                        {{ detailData.description || '无' }}
                    </div>
                </el-descriptions-item>
                <el-descriptions-item label="解决方案" :span="2">
                    <div style="min-height: 60px; padding: 8px; background: #f5f7fa; border-radius: 4px;">
                        {{ detailData.resolutionDetails || '无' }}
                    </div>
                </el-descriptions-item>
            </el-descriptions>
            
            <!-- 关联反馈图片区域 -->
            <div v-if="getAllFeedbackImages().length > 0" style="margin-top: 20px;">
                <h4 style="margin-bottom: 10px;">关联反馈图片</h4>
                <div class="feedback-images">
                    <div class="image-list">
                        <el-image 
                            v-for="(image, index) in getAllFeedbackImages()" 
                            :key="index"
                            :src="image" 
                            :preview-src-list="getAllFeedbackImages()"
                            fit="cover"
                            style="width: 100px; height: 100px; margin-right: 10px; margin-bottom: 10px;">
                            <template #error>
                                <div class="image-slot" style="width: 100px; height: 100px; display: flex; align-items: center; justify-content: center; background: #f5f7fa;">
                                    <span>加载失败</span>
                                </div>
                            </template>
                        </el-image>
                    </div>
                </div>
            </div>
            <template #footer>
                <el-button type="primary" @click="detailDialogVisible = false">关闭</el-button>
            </template>
        </el-dialog>
    </div>
</template>

<script>
import {
    listWorkOrders,
    getWorkOrderById,
    createWorkOrder,
    updateWorkOrder,
    deleteWorkOrder,
    assignWorkOrder,
    completeWorkOrder,
    exportWorkOrders
} from '@/api/OrderManagement'
import { getFeedbacksByOrderNo } from '@/api/Feedback'

export default {
    name: "OrderManagement",
    data() {
        return {
            activeTab: "pending",
            loading: false,
            submitting: false,
            dialogVisible: false,
            completeDialogVisible: false,
            detailDialogVisible: false,
            isEdit: false,
            currentOrder: null,
            searchForm: {
                title: "",
                stationId: "",
                staffId: "",
                status: ""
            },
            pagination: {
                pageNum: 1,
                pageSize: 10,
                total: 0
            },
            pendingOrders: [],
            completedOrders: [],
            orderForm: {
                title: "",
                orderType: "",
                adminId: "",
                description: ""
            },
            completeForm: {
                resolutionDetails: ""
            },
            detailData: {},
            relatedFeedbacks: [],
            orderRules: {
                title: [
                    { required: true, message: '请输入工单标题', trigger: 'blur' }
                ],
                orderType: [
                    { required: true, message: '请选择工单类型', trigger: 'change' }
                ],
                adminId: [
                    { required: true, message: '请输入管理员ID', trigger: 'blur' }
                ],
                stationId: [
                    { required: true, message: '请输入站点ID', trigger: 'blur' }
                ],
                deviceId: [
                    { required: true, message: '请输入设备ID', trigger: 'blur' }
                ],
                deviceType: [
                    { required: true, message: '请选择设备类型', trigger: 'change' }
                ],
                deadline: [
                    { required: true, message: '请选择截止时间', trigger: 'change' }
                ],
                description: [
                    { required: true, message: '请输入问题描述', trigger: 'blur' }
                ]
            },
            completeRules: {
                resolutionDetails: [
                    { required: true, message: '请输入解决方案详情', trigger: 'blur' }
                ]
            }
        };
    },
    computed: {
        dialogTitle() {
            return this.isEdit ? '编辑工单' : '新增工单';
        }
    },
    mounted() {
        this.fetchOrders();
    },
    methods: {
        // 获取工单数据
        async fetchOrders() {
            this.loading = true;
            try {
                console.log('开始获取工单数据...'); // 调试日志
                
                // 使用精简后的API，不传状态参数获取所有工单，前端自己过滤
                const response = await listWorkOrders();
                console.log('API响应:', response); // 调试日志
                
                if (response.code === 200) {
                    let orders = response.data || [];
                    console.log('获取到的工单数据:', orders); // 调试日志
                    console.log('工单数据类型:', typeof orders); // 调试日志
                    console.log('工单数据长度:', Array.isArray(orders) ? orders.length : '不是数组'); // 调试日志
                    
                    // 根据当前标签页过滤数据
                    if (this.activeTab === 'pending') {
                        // 待处理标签页显示非完成状态的工单
                        orders = orders.filter(order => 
                            order.status !== 'completed' && order.status !== 'cancelled'
                        );
                    } else {
                        // 已处理标签页显示已完成状态的工单
                        orders = orders.filter(order => 
                            order.status === 'completed'
                        );
                    }
                    
                    // 应用搜索过滤
                    orders = this.applySearchFilters(orders);
                    
                    if (this.activeTab === 'pending') {
                        this.pendingOrders = orders;
                    } else {
                        this.completedOrders = orders;
                    }
                    this.pagination.total = orders.length;
                    
                    console.log('过滤后的工单数据:', { 
                        pending: this.pendingOrders, 
                        completed: this.completedOrders 
                    }); // 调试日志
                    console.log('表格数据绑定:', {
                        pendingOrders: this.pendingOrders,
                        completedOrders: this.completedOrders
                    }); // 调试日志
                } else {
                    console.error('API返回错误:', response); // 调试日志
                    this.$message.error(response.msg || '获取工单数据失败');
                }
            } catch (error) {
                console.error('获取工单数据错误:', error); // 调试日志
                this.$message.error('获取工单数据失败');
            } finally {
                this.loading = false;
            }
        },

        // 标签页切换
        handleTabClick() {
            this.pagination.pageNum = 1;
            this.fetchOrders();
        },

        // 分页处理
        handleSizeChange(size) {
            this.pagination.pageSize = size;
            this.pagination.pageNum = 1;
            this.fetchOrders();
        },

        handleCurrentChange(page) {
            this.pagination.pageNum = page;
            this.fetchOrders();
        },

        // 搜索处理
        handleSearch() {
            this.pagination.pageNum = 1;
            this.fetchOrders();
        },

        // 应用搜索过滤
        applySearchFilters(orders) {
            let filtered = orders;

            // 按工单标题搜索
            if (this.searchForm.title) {
                filtered = filtered.filter(order =>
                    order.title && order.title.toLowerCase().includes(this.searchForm.title.toLowerCase())
                );
            }

            // 按站点ID搜索
            if (this.searchForm.stationId) {
                filtered = filtered.filter(order =>
                    order.stationId && order.stationId.toString().includes(this.searchForm.stationId)
                );
            }

            // 按运维人员ID搜索
            if (this.searchForm.staffId) {
                filtered = filtered.filter(order =>
                    order.staffId && order.staffId.toString().includes(this.searchForm.staffId)
                );
            }

            // 按状态过滤
            if (this.searchForm.status) {
                filtered = filtered.filter(order => order.status === this.searchForm.status);
            }

            return filtered;
        },

        formatDate(date) {
            if (!date) return "-";
            return new Date(date).toLocaleString();
        },

        getStatusText(status) {
            const statusMap = {
                'pending': '待分配',
                'assigned': '已分配',
                'in_progress': '进行中',
                'completed': '已完成'
            };
            return statusMap[status] || status;
        },

        getStatusTagType(status) {
            const types = {
                'pending': 'warning',
                'assigned': 'info',
                'in_progress': 'primary',
                'completed': 'success'
            };
            return types[status] || 'info';
        },

        getOrderTypeText(orderType) {
            const typeMap = {
                'repair': '维修',
                'inspection': '巡检',
                'maintenance': '维护',
                'other': '其他'
            };
            return typeMap[orderType] || orderType;
        },

        getOrderTypeTagType(orderType) {
            const types = {
                'repair': 'danger',
                'inspection': 'warning',
                'maintenance': 'success',
                'other': 'info'
            };
            return types[orderType] || 'info';
        },

        // 设备类型显示方法
        getDeviceTypeText(deviceType) {
            const typeMap = {
                'charger': '充电桩',
                'cabinet': '电池柜'
            };
            return typeMap[deviceType] || deviceType;
        },

        getDeviceTypeTagType(deviceType) {
            const types = {
                'charger': 'primary',
                'cabinet': 'success'
            };
            return types[deviceType] || 'info';
        },

        // 显示新增工单对话框
        showAddDialog() {
            this.isEdit = false;
            this.dialogVisible = true;
            this.orderForm = {
                title: "",
                orderType: "",
                adminId: "",
                stationId: "",
                deviceId: "",
                deviceType: "",
                deadline: "",
                description: ""
            };
            this.$nextTick(() => {
                if (this.$refs.orderFormRef) {
                    this.$refs.orderFormRef.clearValidate();
                }
            });
        },

        // 编辑工单
        editOrder(order) {
            this.isEdit = true;
            this.currentOrder = order;
            this.orderForm = {
                title: order.title,
                orderType: order.orderType,
                adminId: order.adminId,
                stationId: order.stationId,
                deviceId: order.deviceId,
                deviceType: order.deviceType,
                deadline: order.deadline,
                description: order.description || "",
                status: order.status // 确保包含status字段
            };
            this.dialogVisible = true;
            this.$nextTick(() => {
                if (this.$refs.orderFormRef) {
                    this.$refs.orderFormRef.clearValidate();
                }
            });
        },

        // 分配工单
        async assignOrder(order) {
            try {
                const staffId = await this.$prompt('请输入运维人员ID', '分配工单', {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    inputPattern: /^\d+$/,
                    inputErrorMessage: '请输入有效的运维人员ID'
                });
                
                if (staffId.value) {
                    const response = await assignWorkOrder(order.workOrderId, staffId.value);
                    if (response.code === 200) {
                        this.$message.success(`工单 ${order.workOrderId} 已分配给运维人员 ${staffId.value}`);
                        this.fetchOrders();
                    } else {
                        this.$message.error(response.msg || '分配失败');
                    }
                }
            } catch (error) {
                if (error !== 'cancel') {
                    this.$message.error('分配失败');
                }
            }
        },

        // 开始工单（精简后不再有专门的开始方法，通过更新状态实现）
        async startOrder(order) {
            try {
                await this.$confirm(`确定要开始工单 ${order.workOrderId} 吗？`, '提示', {
                    type: 'warning'
                });
                
                // 更新工单状态为进行中
                const updateData = {
                    ...order,
                    status: 'in_progress'
                };
                const response = await updateWorkOrder(order.workOrderId, updateData);
                if (response.code === 200) {
                    this.$message.success(`工单 ${order.workOrderId} 已开始`);
                    this.fetchOrders();
                } else {
                    this.$message.error(response.msg || '开始工单失败');
                }
            } catch (error) {
                if (error !== 'cancel') {
                    this.$message.error('开始工单失败');
                }
            }
        },

        // 完成工单
        completeOrder(order) {
            this.currentOrder = order;
            this.completeForm = {
                resolutionDetails: ""
            };
            this.completeDialogVisible = true;
            this.$nextTick(() => {
                if (this.$refs.completeFormRef) {
                    this.$refs.completeFormRef.clearValidate();
                }
            });
        },

        // 删除工单
        async deleteOrder(order) {
            try {
                await this.$confirm(`确定要删除工单 ${order.workOrderId} 吗？`, '提示', {
                    type: 'warning'
                });
                
                const response = await deleteWorkOrder(order.workOrderId);
                if (response.code === 200) {
                    this.$message.success('工单删除成功');
                    this.fetchOrders();
                } else {
                    this.$message.error(response.msg || '删除失败');
                }
            } catch (error) {
                if (error !== 'cancel') {
                    this.$message.error('删除失败');
                }
            }
        },

        // 查看详情
        async viewDetail(order) {
            this.detailData = { ...order };
            this.detailDialogVisible = true;
            // 查找关联的反馈（从工单title中提取orderNo）
            const orderNo = this.extractOrderNoFromTitle(order.title);
            console.log('工单详情 - title:', order.title, '提取的orderNo:', orderNo);
            if (orderNo) {
                await this.loadRelatedFeedbacksByOrderNo(orderNo);
            } else {
                this.relatedFeedbacks = [];
                console.log('工单详情 - 无法从title中提取orderNo，清空关联反馈');
            }
        },
        // 从工单title中提取订单编号
        // 格式：用户反馈处理：订单反馈 - C2025122700000053
        extractOrderNoFromTitle(title) {
            if (!title) return null;
            // 匹配 "用户反馈处理：订单反馈 - C2025122700000053" 格式
            // 正则表达式更宽松，匹配 "用户反馈处理：" 后跟任意内容，然后是 " - " 后跟订单号
            const match = title.match(/用户反馈处理[：:].*?[ -]+([CS]\d+)/);
            if (match && match[1]) {
                return match[1];
            }
            // 如果上面的正则不匹配，尝试更宽松的匹配：直接匹配订单号格式
            const match2 = title.match(/([CS]\d{15})/);
            if (match2 && match2[1]) {
                return match2[1];
            }
            return null;
        },
        // 根据订单编号加载关联的反馈
        async loadRelatedFeedbacksByOrderNo(orderNo) {
            try {
                console.log('加载关联反馈 - orderNo:', orderNo);
                // 直接通过订单编号查询反馈
                const response = await getFeedbacksByOrderNo(orderNo);
                console.log('加载关联反馈 - API响应:', response);
                if (response.code === 200) {
                    const feedbacks = response.data || [];
                    console.log('加载关联反馈 - 查询到的反馈数量:', feedbacks.length);
                    // 过滤出有图片的反馈
                    this.relatedFeedbacks = feedbacks.filter(fb => {
                        const hasImages = fb.imageUrls && fb.imageUrls.trim() !== '';
                        console.log('反馈检查 - feedbackId:', fb.feedbackId, 'imageUrls:', fb.imageUrls, 'hasImages:', hasImages);
                        return hasImages;
                    });
                    console.log('加载关联反馈 - 有图片的反馈数量:', this.relatedFeedbacks.length);
                    if (this.relatedFeedbacks.length > 0) {
                        const images = this.getAllFeedbackImages();
                        console.log('加载关联反馈 - 提取的图片URL列表:', images);
                    }
                } else {
                    console.error('加载关联反馈失败 - API返回错误码:', response.code, response.message);
                    this.relatedFeedbacks = [];
                }
            } catch (error) {
                console.error('加载关联反馈失败 - 异常:', error);
                this.relatedFeedbacks = [];
            }
        },
        // 获取所有反馈图片
        getAllFeedbackImages() {
            const images = [];
            this.relatedFeedbacks.forEach(feedback => {
                if (feedback.imageUrls) {
                    const imageList = this.getImageList(feedback.imageUrls);
                    images.push(...imageList);
                }
            });
            return images;
        },
        // 解析图片URL列表（与Feedback.vue中的方法相同）
        getImageList(imageUrls) {
            if (!imageUrls) return [];
            try {
                // 尝试解析为JSON（兼容旧格式）
                if (typeof imageUrls === 'string' && imageUrls.trim().startsWith('[')) {
                    return JSON.parse(imageUrls);
                }
                // 如果是逗号分隔的URL字符串，直接分割
                if (typeof imageUrls === 'string') {
                    return imageUrls.split(',').map(url => url.trim()).filter(url => url);
                }
                // 如果是数组，直接返回
                if (Array.isArray(imageUrls)) {
                    return imageUrls;
                }
                return [];
            } catch (e) {
                // 如果JSON解析失败，尝试按逗号分割
                if (typeof imageUrls === 'string') {
                    return imageUrls.split(',').map(url => url.trim()).filter(url => url);
                }
                return [];
            }
        },

        // 处理表单提交
        async handleSubmit() {
            try {
                await this.$refs.orderFormRef.validate();
                this.submitting = true;
                
                let response;
                if (this.isEdit) {
                    // 编辑时只传递表单中修改的字段，避免覆盖重要字段
                    const updateData = {
                        // 只包含表单中的可编辑字段
                        title: this.orderForm.title,
                        orderType: this.orderForm.orderType,
                        adminId: this.orderForm.adminId ? parseInt(this.orderForm.adminId) : null,
                        stationId: this.orderForm.stationId ? parseInt(this.orderForm.stationId) : null,
                        deviceId: this.orderForm.deviceId ? parseInt(this.orderForm.deviceId) : null,
                        deviceType: this.orderForm.deviceType,
                        deadline: this.orderForm.deadline,
                        description: this.orderForm.description
                    };

                    // 确保工单ID在请求URL中，而不是请求体中
                    console.log('编辑工单提交数据:', updateData); // 调试日志
                    response = await updateWorkOrder(this.currentOrder.workOrderId, updateData);
                } else {
                    console.log('新增工单提交数据:', this.orderForm); // 调试日志
                    response = await createWorkOrder(this.orderForm);
                }
                
                if (response.code === 200) {
                    this.$message.success(this.isEdit ? '工单更新成功' : '工单添加成功');
                    this.dialogVisible = false;
                    this.fetchOrders();
                } else {
                    this.$message.error(response.msg || '操作失败');
                }
            } catch (error) {
                if (error.name !== 'ValidationError') {
                    this.$message.error('操作失败');
                }
            } finally {
                this.submitting = false;
            }
        },

        // 处理完成工单提交
        async handleCompleteSubmit() {
            try {
                await this.$refs.completeFormRef.validate();
                this.submitting = true;
                
                const response = await completeWorkOrder(this.currentOrder.workOrderId, this.completeForm.resolutionDetails);
                
                if (response.code === 200) {
                    this.$message.success('工单完成成功');
                    this.completeDialogVisible = false;
                    this.fetchOrders();
                } else {
                    this.$message.error(response.msg || '完成工单失败');
                }
            } catch (error) {
                if (error.name !== 'ValidationError') {
                    this.$message.error('完成工单失败');
                }
            } finally {
                this.submitting = false;
            }
        },

        // 处理对话框关闭
        handleDialogClose() {
            this.dialogVisible = false;
            this.orderForm = {
                title: "",
                orderType: "",
                adminId: "",
                stationId: "",
                deviceId: "",
                deviceType: "",
                deadline: "",
                description: ""
            };
        },

        // 表格筛选处理
        filterHandler(value, row, column) {
            const property = column.property;
            return row[property] === value;
        },

        // 排序处理
        handleSortChange({ prop, order }) {
            if (prop && order) {
                const sortOrder = order === 'ascending' ? 'asc' : 'desc';
                this.$message.info(`按 ${prop} ${sortOrder} 排序`);
                // 这里可以调用排序API
            }
        },

        // 导出数据
        async exportData() {
            try {
                this.loading = true;

                // 构建查询参数
                const params = {};
                if (this.searchForm.status) {
                    params.status = this.searchForm.status;
                }
                // 可以根据需要添加时间范围过滤等参数

                // 调用导出接口
                const response = await exportWorkOrders(params);

                // 创建下载链接
                const blob = new Blob([response.data], {
                    type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
                });

                // 从响应头获取文件名
                const contentDisposition = response.headers['content-disposition'];
                let fileName = '工单数据.xlsx';
                if (contentDisposition) {
                    // 优先匹配 RFC 5987 编码格式 filename*=UTF-8''encoded
                    const rfc5987Match = contentDisposition.match(/filename\*=UTF-8''([^;]+)/);
                    if (rfc5987Match) {
                        fileName = decodeURIComponent(rfc5987Match[1]);
                    } else {
                        // 回退到传统的 filename="..." 格式
                        const fileNameMatch = contentDisposition.match(/filename="([^"]+)"/);
                        if (fileNameMatch) {
                            fileName = fileNameMatch[1];
                        }
                    }
                }

                const url = window.URL.createObjectURL(blob);
                const link = document.createElement('a');
                link.href = url;
                link.download = fileName;
                document.body.appendChild(link);
                link.click();
                document.body.removeChild(link);
                window.URL.revokeObjectURL(url);

                this.$message.success('导出成功！');
            } catch (error) {
                console.error('导出失败:', error);
                this.$message.error('导出失败: ' + (error.message || '未知错误'));
            } finally {
                this.loading = false;
            }
        }
    }
};
</script>

<style scoped>
.order-management-container {
    padding: 20px;
}

.card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.header-actions {
    display: flex;
    gap: 10px;
}

.search-filter {
    margin-bottom: 20px;
}

.pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
}

.danger-btn {
    color: #f56c6c;
}

.danger-btn:hover {
    color: #f78989;
}

.feedback-images {
    margin-top: 10px;
}

.image-list {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
}
</style>
