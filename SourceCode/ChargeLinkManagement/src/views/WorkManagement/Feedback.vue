<template>
    <div class="feedback-container">
        <el-card shadow="never">
            <template #header>
                <div class="card-header">
                    <span>用户问题反馈</span>
                    <div class="header-actions">
                        <el-button type="primary" size="small" @click="fetchFeedbacks" :loading="loading">
                            <i class="el-icon-refresh"></i> 刷新
                        </el-button>
                        <el-button
                            v-if="selectedFeedbacks.length > 0"
                            type="warning"
                            size="small"
                            @click="handleBatchProcess">
                            批量处理
                        </el-button>
                        <el-button
                            v-if="selectedFeedbacks.length > 0"
                            type="danger"
                            size="small"
                            @click="handleBatchDelete">
                            批量删除
                        </el-button>
                        <el-button type="success" size="small" @click="handleExport">
                            <i class="el-icon-download"></i> 导出
                        </el-button>
                    </div>
                </div>
            </template>

            <!-- 筛选条件 -->
            <div class="filter-section">
                <el-form :inline="true" :model="filterForm" size="small">
                    <el-form-item label="反馈类型">
                        <el-select v-model="filterForm.feedbackType" placeholder="全部" clearable style="width: 150px;">
                            <el-option label="全部" value=""></el-option>
                            <el-option label="设备故障" value="malfunction"></el-option>
                            <el-option label="服务投诉" value="complaint"></el-option>
                            <el-option label="其他问题" value="other"></el-option>
                        </el-select>
                    </el-form-item>
                    <el-form-item label="状态">
                        <el-select v-model="filterForm.status" placeholder="全部" clearable style="width: 150px;">
                            <el-option label="全部" value=""></el-option>
                            <el-option label="处理中" value="processing"></el-option>
                            <el-option label="已解决" value="resolved"></el-option>
                        </el-select>
                    </el-form-item>
                    <el-form-item label="时间范围">
                        <el-date-picker
                            v-model="filterForm.dateRange"
                            type="daterange"
                            range-separator="至"
                            start-placeholder="开始日期"
                            end-placeholder="结束日期"
                            format="YYYY-MM-DD"
                            value-format="YYYY-MM-DD">
                        </el-date-picker>
                    </el-form-item>
                    <el-form-item>
                        <el-button type="primary" @click="handleFilter">查询</el-button>
                        <el-button @click="resetFilter">重置</el-button>
                    </el-form-item>
                </el-form>
            </div>

            <!-- 统计信息 -->
            <div class="statistics-section">
                <el-row :gutter="20">
                    <el-col :span="8">
                        <div class="stat-card">
                            <div class="stat-number">{{ statistics.total }}</div>
                            <div class="stat-label">总反馈数</div>
                        </div>
                    </el-col>
                    <el-col :span="8">
                        <div class="stat-card processing">
                            <div class="stat-number">{{ statistics.processing }}</div>
                            <div class="stat-label">处理中</div>
                        </div>
                    </el-col>
                    <el-col :span="8">
                        <div class="stat-card resolved">
                            <div class="stat-number">{{ statistics.resolved }}</div>
                            <div class="stat-label">已解决</div>
                        </div>
                    </el-col>
                </el-row>
            </div>

            <!-- 反馈列表 -->
            <el-table 
                :data="paginatedFeedbacks" 
                style="width: 100%" 
                v-loading="loading"
                @selection-change="handleSelectionChange">
                <el-table-column type="selection" width="55" />
                <el-table-column prop="feedbackId" label="反馈ID" width="100" />
                <el-table-column prop="title" label="反馈标题" width="200" show-overflow-tooltip />
                <el-table-column prop="userId" label="用户ID" width="100" />
                <el-table-column prop="userName" label="用户姓名" width="120" />
                <el-table-column prop="contactInfo" label="联系方式" width="150" />
                <el-table-column prop="feedbackType" label="反馈类型" width="120">
                    <template #default="{ row }">
                        <el-tag :type="getFeedbackTypeTagType(row.feedbackType)">
                            {{ getFeedbackTypeText(row.feedbackType) }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="createdTime" label="反馈时间" width="180" sortable>
                    <template #default="{ row }">
                        {{ formatDate(row.createdTime) }}
                    </template>
                </el-table-column>
                <el-table-column label="状态" width="100">
                    <template #default="{ row }">
                        <el-tag :type="getStatusTagType(row.status)">
                            {{ getStatusText(row.status) }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column label="关联工单" width="120">
                    <template #default="{ row }">
                        <el-button 
                            v-if="row.workOrderId" 
                            type="text" 
                            size="small" 
                            @click="viewWorkOrder(row.workOrderId)">
                            {{ row.workOrderId }}
                        </el-button>
                        <span v-else>-</span>
                    </template>
                </el-table-column>
                <el-table-column label="操作" width="200" fixed="right">
                    <template #default="{ row }">
                        <el-button type="text" size="small" @click="viewDetail(row)">查看详情</el-button>
                    </template>
                </el-table-column>
            </el-table>

            <!-- 分页 -->
            <div class="pagination-container">
                <el-pagination
                    @size-change="handleSizeChange"
                    @current-change="handleCurrentChange"
                    :current-page="pagination.page"
                    :page-sizes="[10, 20, 50, 100]"
                    :page-size="pagination.size"
                    layout="total, sizes, prev, pager, next, jumper"
                    :total="pagination.total">
                </el-pagination>
            </div>
        </el-card>

        <!-- 反馈详情对话框 -->
        <el-dialog title="反馈详情" v-model="dialogVisible" width="800px">
            <div v-if="currentFeedback">
                <el-descriptions :column="2" border>
                    <el-descriptions-item label="反馈ID">{{ currentFeedback.feedbackId }}</el-descriptions-item>
                    <el-descriptions-item label="用户ID">{{ currentFeedback.userId }}</el-descriptions-item>
                    <el-descriptions-item label="用户姓名">{{ currentFeedback.userName || '-' }}</el-descriptions-item>
                    <el-descriptions-item label="联系方式">{{ currentFeedback.contactInfo }}</el-descriptions-item>
                    <el-descriptions-item label="反馈时间">{{ formatDate(currentFeedback.createdTime) }}</el-descriptions-item>
                    <el-descriptions-item label="反馈类型">
                        <el-tag :type="getFeedbackTypeTagType(currentFeedback.feedbackType)">
                            {{ getFeedbackTypeText(currentFeedback.feedbackType) }}
                        </el-tag>
                    </el-descriptions-item>
                    <el-descriptions-item label="状态">
                        <el-tag :type="getStatusTagType(currentFeedback.status)">
                            {{ getStatusText(currentFeedback.status) }}
                        </el-tag>
                    </el-descriptions-item>
                    <el-descriptions-item label="关联工单">
                        <span v-if="currentFeedback.workOrderId">
                            <el-button type="text" @click="viewWorkOrder(currentFeedback.workOrderId)">
                                {{ currentFeedback.workOrderId }}
                            </el-button>
                        </span>
                        <span v-else>-</span>
                    </el-descriptions-item>
                    <el-descriptions-item label="站点信息" v-if="currentFeedback.stationHint">
                        {{ currentFeedback.stationHint }}
                    </el-descriptions-item>
                </el-descriptions>
                
                <div class="feedback-content">
                    <h4>反馈标题</h4>
                    <p>{{ currentFeedback.title || '-' }}</p>
                </div>
                
                <div class="feedback-content">
                    <h4>反馈内容</h4>
                    <p>{{ currentFeedback.description || '-' }}</p>
                </div>
                
                <div class="feedback-images" v-if="getImageList(currentFeedback.imageUrls).length > 0">
                    <h4>相关图片</h4>
                    <div class="image-list">
                        <el-image 
                            v-for="(image, index) in getImageList(currentFeedback.imageUrls)" 
                            :key="index"
                            :src="image" 
                            :preview-src-list="getImageList(currentFeedback.imageUrls)"
                            fit="cover"
                            style="width: 100px; height: 100px; margin-right: 10px; margin-bottom: 10px;">
                            <template #error>
                                <div class="image-slot" style="width: 100px; height: 100px; display: flex; align-items: center; justify-content: center; background: #f5f7fa;">
                                    <span style="font-size: 12px; color: #909399;">加载失败</span>
                                </div>
                            </template>
                        </el-image>
                    </div>
                </div>
                
                <div class="feedback-reply" v-if="currentFeedback.reply">
                    <h4>处理回复</h4>
                    <div class="reply-content">{{ currentFeedback.reply }}</div>
                    <div class="reply-time" v-if="currentFeedback.replyTime">
                        回复时间：{{ formatDate(currentFeedback.replyTime) }}
                    </div>
                </div>
                
                <div class="feedback-actions" v-if="currentFeedback.status === 'processing'">
                    <el-divider></el-divider>
                    <h4>处理操作</h4>
                    <el-form :model="processForm" label-width="80px">
                        <el-form-item label="处理状态">
                            <el-radio-group v-model="processForm.status">
                                <el-radio label="resolved">已解决</el-radio>
                            </el-radio-group>
                        </el-form-item>
                        <el-form-item label="处理回复">
                            <el-input 
                                type="textarea" 
                                :rows="4" 
                                v-model="processForm.reply" 
                                placeholder="请输入处理回复内容">
                            </el-input>
                        </el-form-item>
                    </el-form>
                </div>
            </div>
            <template #footer>
                <span class="dialog-footer">
                    <el-button @click="dialogVisible = false">关闭</el-button>
                    <el-button
                        v-if="currentFeedback.status === 'processing'"
                        type="primary"
                        @click="handleUpdateStatus">
                        标记为已解决
                    </el-button>
                </span>
            </template>
        </el-dialog>

        <!-- 批量处理对话框 -->
        <el-dialog title="批量处理反馈" v-model="batchProcessDialogVisible" width="600px">
            <el-form :model="batchProcessForm" label-width="100px">
                <el-form-item label="处理状态">
                    <el-radio-group v-model="batchProcessForm.status">
                        <el-radio label="resolved">已解决</el-radio>
                    </el-radio-group>
                </el-form-item>
                <el-form-item label="处理回复">
                    <el-input
                        type="textarea"
                        :rows="4"
                        v-model="batchProcessForm.reply"
                        placeholder="请输入处理回复内容">
                    </el-input>
                </el-form-item>
            </el-form>
            <template #footer>
                <span class="dialog-footer">
                    <el-button @click="batchProcessDialogVisible = false">取消</el-button>
                    <el-button type="primary" @click="confirmBatchProcess">确认处理</el-button>
                </span>
            </template>
        </el-dialog>
    </div>
</template>

<script>
import { getFeedbacksByPage, updateFeedbackStatus, getFeedbackDetail, batchUpdateFeedbackStatus, batchDeleteFeedbacks, exportFeedbacks, getFeedbackStatistics } from '@/api/Feedback';

export default {
    name: "Feedback",
    data() {
        return {
            loading: false,
            feedbacks: [],
            selectedFeedbacks: [],
            dialogVisible: false,
            currentFeedback: null,
            batchProcessDialogVisible: false,
            filterForm: {
                feedbackType: '',
                status: '',
                dateRange: []
            },
            pagination: {
                page: 1,
                size: 20,
                total: 0
            },
            processForm: {
                status: 'resolved',
                reply: ''
            },
            batchProcessForm: {
                status: 'resolved',
                reply: ''
            },
            statistics: {
                total: 0,
                processing: 0,
                resolved: 0
            }
        };
    },
    computed: {
        paginatedFeedbacks() {
            // 直接返回从后端获取的数据，不再进行前端分页
            return this.feedbacks;
        }
    },
    mounted() {
        this.fetchFeedbacks();
    },
    methods: {
        async fetchFeedbacks() {
            this.loading = true;
            try {
                const params = {
                    page: this.pagination.page,
                    size: this.pagination.size,
                    feedbackType: this.filterForm.feedbackType || undefined,
                    status: this.filterForm.status || undefined,
                    startDate: this.filterForm.dateRange && this.filterForm.dateRange.length > 0 ? this.filterForm.dateRange[0] : undefined,
                    endDate: this.filterForm.dateRange && this.filterForm.dateRange.length > 1 ? this.filterForm.dateRange[1] : undefined
                };
                
                const response = await getFeedbacksByPage(params);
                if (response.code === 200) {
                    this.feedbacks = response.data.records || [];
                    this.pagination.total = response.data.total || 0;
                    // 不再需要前端计算统计数据，使用后端返回的统计数据
                    await this.fetchStatistics();
                } else {
                    this.$message.error(response.message || '获取反馈数据失败');
                    this.feedbacks = [];
                    this.pagination.total = 0;
                }
            } catch (error) {
                console.error('获取反馈数据失败:', error);
                this.$message.error('获取反馈数据失败');
                this.feedbacks = [];
                this.pagination.total = 0;
            } finally {
                this.loading = false;
            }
        },
        async fetchStatistics() {
            try {
                const params = {
                    feedbackType: this.filterForm.feedbackType || undefined,
                    status: undefined, // 获取所有状态的统计数据
                    startDate: this.filterForm.dateRange && this.filterForm.dateRange.length > 0 ? this.filterForm.dateRange[0] : undefined,
                    endDate: this.filterForm.dateRange && this.filterForm.dateRange.length > 1 ? this.filterForm.dateRange[1] : undefined
                };
                
                const response = await getFeedbackStatistics(params);
                if (response.code === 200) {
                    this.statistics = response.data || {
                        total: 0,
                        processing: 0,
                        resolved: 0
                    };
                }
            } catch (error) {
                console.error('获取统计数据失败:', error);
                // 如果获取统计数据失败，使用当前页面数据计算
                this.calculateLocalStatistics();
            }
        },
        calculateLocalStatistics() {
            this.statistics.total = this.feedbacks.length;
            this.statistics.processing = this.feedbacks.filter(f => f.status === 'processing').length;
            this.statistics.resolved = this.feedbacks.filter(f => f.status === 'resolved').length;
        },
        handleFilter() {
            this.pagination.page = 1;
            this.fetchFeedbacks();
        },
        resetFilter() {
            this.filterForm = {
                feedbackType: '',
                status: '',
                dateRange: []
            };
            this.pagination.page = 1;
            this.fetchFeedbacks();
        },
        handleSizeChange(size) {
            this.pagination.size = size;
            this.pagination.page = 1;
            this.fetchFeedbacks();
        },
        handleCurrentChange(page) {
            this.pagination.page = page;
            this.fetchFeedbacks();
        },
        handleSelectionChange(selection) {
            this.selectedFeedbacks = selection;
        },
        async viewDetail(feedback) {
            try {
                const response = await getFeedbackDetail(feedback.feedbackId);
                if (response.code === 200) {
                    this.currentFeedback = response.data;
                    this.processForm = {
                        status: 'resolved',
                        reply: response.data.adminNotes || ''
                    };
                    this.dialogVisible = true;
                } else {
                    this.$message.error(response.message || '获取反馈详情失败');
                }
            } catch (error) {
                console.error('获取反馈详情失败:', error);
                this.$message.error('获取反馈详情失败');
            }
        },
        handleProcess(feedback) {
            this.viewDetail(feedback);
        },
        async handleUpdateStatus() {
            try {
                // 只能设置为已解决状态，使用专门的resolve接口
                const response = await updateFeedbackStatus(this.currentFeedback.feedbackId, {
                    status: 'resolved',
                    adminNotes: this.processForm.reply
                });

                if (response.code === 200) {
                    this.$message.success('反馈已标记为已解决');
                    this.dialogVisible = false;
                    await this.fetchFeedbacks();
                } else {
                    this.$message.error(response.message || '更新反馈状态失败');
                }
            } catch (error) {
                console.error('更新反馈状态失败:', error);
                this.$message.error('更新反馈状态失败');
            }
        },
        viewWorkOrder(workOrderId) {
            // 跳转到工单详情页面
            this.$router.push({
                name: 'WorkOrderDetail',
                params: { id: workOrderId }
            });
        },
        getStatusText(status) {
            const statusMap = {
                'processing': '处理中',
                'resolved': '已解决'
            };
            return statusMap[status] || status;
        },
        getStatusTagType(status) {
            const types = {
                'processing': 'primary',
                'resolved': 'success'
            };
            return types[status] || 'info';
        },
        getFeedbackTypeText(type) {
            const typeMap = {
                'malfunction': '设备故障',
                'complaint': '服务投诉',
                'other': '其他问题'
            };
            return typeMap[type] || type;
        },
        getFeedbackTypeTagType(type) {
            const types = {
                'malfunction': 'danger',
                'complaint': 'warning',
                'other': 'info'
            };
            return types[type] || 'info';
        },
        formatDate(date) {
            if (!date) return "-";
            return new Date(date).toLocaleString();
        },
        getImageList(imageUrls) {
            if (!imageUrls) {
                console.log('getImageList: imageUrls为空');
                return [];
            }
            try {
                console.log('getImageList: 输入值类型=', typeof imageUrls, '值=', imageUrls);
                // 尝试解析为JSON（兼容旧格式）
                if (typeof imageUrls === 'string' && imageUrls.trim().startsWith('[')) {
                    const parsed = JSON.parse(imageUrls);
                    console.log('getImageList: JSON解析结果=', parsed);
                    return Array.isArray(parsed) ? parsed : [];
                }
                // 如果是逗号分隔的URL字符串，直接分割
                if (typeof imageUrls === 'string') {
                    const urls = imageUrls.split(',').map(url => url.trim()).filter(url => url.length > 0);
                    console.log('getImageList: 逗号分割结果=', urls);
                    return urls;
                }
                // 如果是数组，直接返回
                if (Array.isArray(imageUrls)) {
                    console.log('getImageList: 直接返回数组=', imageUrls);
                    return imageUrls;
                }
                console.log('getImageList: 无法处理，返回空数组');
                return [];
            } catch (e) {
                console.error('getImageList: JSON解析失败', e);
                // 如果JSON解析失败，尝试按逗号分割
                if (typeof imageUrls === 'string') {
                    const urls = imageUrls.split(',').map(url => url.trim()).filter(url => url.length > 0);
                    console.log('getImageList: 异常处理-逗号分割结果=', urls);
                    return urls;
                }
                return [];
            }
        },
        handleBatchProcess() {
            this.batchProcessForm = {
                status: 'resolved',
                reply: ''
            };
            this.batchProcessDialogVisible = true;
        },
        async confirmBatchProcess() {
            try {
                const ids = this.selectedFeedbacks.map(f => f.feedbackId);
                const response = await batchUpdateFeedbackStatus(ids, {
                    status: this.batchProcessForm.status,
                    reply: this.batchProcessForm.reply
                });
                
                if (response.code === 200) {
                    this.$message.success(`批量处理成功，影响${response.data.affectedCount}条记录`);
                    this.batchProcessDialogVisible = false;
                    await this.fetchFeedbacks();
                } else {
                    this.$message.error(response.message || '批量处理失败');
                }
            } catch (error) {
                console.error('批量处理失败:', error);
                this.$message.error('批量处理失败');
            }
        },
        async handleBatchDelete() {
            try {
                await this.$confirm('确定要删除选中的反馈吗？此操作不可恢复', '提示', {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    type: 'warning'
                });
                
                const ids = this.selectedFeedbacks.map(f => f.feedbackId);
                const response = await batchDeleteFeedbacks(ids);
                
                if (response.code === 200) {
                    this.$message.success(`批量删除成功，影响${response.data.affectedCount}条记录`);
                    await this.fetchFeedbacks();
                } else {
                    this.$message.error(response.message || '批量删除失败');
                }
            } catch (error) {
                if (error !== 'cancel') {
                    console.error('批量删除失败:', error);
                    this.$message.error('批量删除失败');
                }
            }
        },
        async handleExport() {
            try {
                const params = {
                    feedbackType: this.filterForm.feedbackType || undefined,
                    status: this.filterForm.status || undefined,
                    startDate: this.filterForm.dateRange && this.filterForm.dateRange.length > 0 ? this.filterForm.dateRange[0] : undefined,
                    endDate: this.filterForm.dateRange && this.filterForm.dateRange.length > 1 ? this.filterForm.dateRange[1] : undefined
                };

                const response = await exportFeedbacks(params);

                // 创建下载链接
                const blob = new Blob([response.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' });

                // 从响应头获取文件名
                const contentDisposition = response.headers['content-disposition'];
                let fileName = '反馈数据.xlsx';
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

                this.$message.success('导出成功');
            } catch (error) {
                console.error('导出失败:', error);
                this.$message.error('导出失败');
            }
        }
    }
};
</script>

<style lang="scss" scoped>
.feedback-container {
    padding: 20px;

    .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        font-weight: bold;
    }

    .filter-section {
        margin-bottom: 20px;
        padding: 15px;
        background-color: #f5f7fa;
        border-radius: 4px;
    }

    .statistics-section {
        margin-bottom: 20px;

        .stat-card {
            background: #fff;
            border-radius: 4px;
            padding: 20px;
            text-align: center;
            box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);

            .stat-number {
                font-size: 24px;
                font-weight: bold;
                color: #303133;
                margin-bottom: 8px;
            }

            .stat-label {
                font-size: 14px;
                color: #909399;
            }

            &.processing {
                border-left: 4px solid #409eff;
            }

            &.resolved {
                border-left: 4px solid #67c23a;
            }
        }
    }

    .pagination-container {
        margin-top: 20px;
        text-align: right;
    }

    .feedback-content, .feedback-reply, .feedback-images {
        margin-top: 20px;
    }

    .feedback-content h4, .feedback-reply h4, .feedback-images h4 {
        margin-bottom: 10px;
        color: #303133;
        font-weight: bold;
    }

    .feedback-content p {
        line-height: 1.6;
        color: #606266;
    }

    .image-list {
        display: flex;
        flex-wrap: wrap;
        gap: 10px;
    }

    .reply-content {
        background: #f0f9ff;
        padding: 15px;
        border-radius: 4px;
        border-left: 4px solid #409eff;
        line-height: 1.6;
        color: #606266;
    }

    .reply-time {
        margin-top: 10px;
        font-size: 12px;
        color: #909399;
    }

    .feedback-actions {
        margin-top: 20px;
    }

    .dialog-footer {
        text-align: right;
    }
}
</style>
