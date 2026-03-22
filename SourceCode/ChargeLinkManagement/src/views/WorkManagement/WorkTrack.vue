<template>
    <div class="work-track-container">
        <el-row :gutter="20" class="summary-cards">
            <el-col :span="8">
                <el-card shadow="hover">
                    <div class="card-content">
                        <div class="card-icon">
                            <el-icon><UserFilled /></el-icon>
                        </div>
                        <div class="card-text">
                            <div class="card-title">总人数</div>
                            <div class="card-value">{{ totalPersonnel }}</div>
                        </div>
                    </div>
                </el-card>
            </el-col>
            <el-col :span="8">
                <el-card shadow="hover">
                    <div class="card-content">
                        <div class="card-icon">
                            <el-icon><Avatar /></el-icon>
                        </div>
                        <div class="card-text">
                            <div class="card-title">在岗人数</div>
                            <div class="card-value">{{ activePersonnel }}</div>
                        </div>
                    </div>
                </el-card>
            </el-col>
            <el-col :span="8">
                <el-card shadow="hover">
                    <div class="card-content">
                        <div class="card-icon">
                            <el-icon><Finished /></el-icon>
                        </div>
                        <div class="card-text">
                            <div class="card-title">可用人员</div>
                            <div class="card-value">{{ availablePersonnel }}</div>
                        </div>
                    </div>
                </el-card>
            </el-col>
        </el-row>

        <el-card shadow="never">
            <template #header>
                <div class="card-header">
                    <span>运维人员管理</span>
                    <div class="header-actions">
                        <el-button type="primary" @click="showImportDialog">Excel导入</el-button>
                        <el-button @click="exportData">导出数据</el-button>
                    </div>
                </div>
            </template>

            <div class="search-filter">
                <el-form :model="searchForm" label-width="80px">
                    <el-row :gutter="20">
                        <el-col :span="8">
                            <el-form-item label="姓名">
                                <el-input v-model="searchForm.name" placeholder="输入姓名" clearable />
                            </el-form-item>
                        </el-col>
                        <el-col :span="8">
                            <el-form-item label="工作状态">
                                <el-select v-model="searchForm.workStatus" placeholder="选择工作状态" clearable style="width: 100%">
                                    <el-option label="可用" value="available" />
                                    <el-option label="忙碌" value="busy" />
                                    <el-option label="下班" value="off_duty" />
                                </el-select>
                            </el-form-item>
                        </el-col>
                        <el-col :span="8">
                            <el-form-item label="账户状态">
                                <el-select v-model="searchForm.accountStatus" placeholder="选择账户状态" clearable style="width: 100%">
                                    <el-option label="活跃" value="active" />
                                    <el-option label="非活跃" value="inactive" />
                                    <el-option label="已禁用" value="banned" />
                                </el-select>
                            </el-form-item>
                        </el-col>
                    </el-row>
                </el-form>
            </div>

            <el-table :data="filteredPersonnel" style="width: 100%" v-loading="loading">
                <el-table-column prop="staffId" label="人员ID" width="100" />
                <el-table-column prop="name" label="姓名" width="120" />
                <el-table-column prop="phoneNumber" label="联系电话" width="150" />
                <el-table-column prop="employeeId" label="员工编号" width="120" />
                <el-table-column prop="assignedZone" label="分配区域" width="150" />
                <el-table-column label="工作状态" width="120">
                    <template #default="{ row }">
                        <el-tag :type="getWorkStatusTagType(row.workStatus)">
                            {{ getWorkStatusText(row.workStatus) }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column label="账户状态" width="120">
                    <template #default="{ row }">
                        <el-tag :type="getAccountStatusTagType(row.accountStatus)">
                            {{ getAccountStatusText(row.accountStatus) }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column label="操作" width="80" fixed="right">
                    <template #default="{ row }">
                        <el-button type="danger" size="small" @click="deletePerson(row)">
                            删除
                        </el-button>
                    </template>
                </el-table-column>
            </el-table>
        </el-card>

        <!-- Excel导入对话框 -->
        <el-dialog
            title="Excel批量导入运维人员"
            v-model="importDialogVisible"
            width="800px"
            @close="resetImportDialog">
            <div class="import-instructions">
                <h3>导入说明：</h3>
                <p>1. 请下载<a href="#" @click="downloadTemplate" style="color: #409eff;">CSV模板</a>并按照模板格式填写数据</p>
                <p>2. Excel/CSV文件必须包含以下列（按顺序）：</p>
                <ul>
                    <li><strong>姓名</strong>：必填，运维人员姓名</li>
                    <li><strong>手机号</strong>：必填，11位手机号码</li>
                    <li><strong>员工编号</strong>：必填，唯一员工标识</li>
                    <li><strong>分配区域</strong>：必填，负责的工作区域</li>
                    <li><strong>工作状态</strong>：可选，可用/忙碌/下班/值班，默认为"可用"</li>
                    <li><strong>账户状态</strong>：可选，活跃/非活跃/已禁用/已暂停，默认为"活跃"</li>
                </ul>
                <p>3. 新导入的运维人员初始密码为：<strong>123456</strong></p>
            </div>

            <el-upload
                ref="uploadRef"
                :auto-upload="false"
                :show-file-list="true"
                :limit="1"
                accept=".xlsx,.xls,.csv"
                :on-change="handleFileChange"
                :on-exceed="handleExceed"
                drag>
                <i class="el-icon-upload"></i>
                <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
                <template #tip>
                    <div class="el-upload__tip">
                        只能上传xlsx/xls/csv文件，且不超过10MB
                    </div>
                </template>
            </el-upload>

            <div v-if="importResult" class="import-result">
                <el-divider></el-divider>
                <h3>导入结果：</h3>
                <el-descriptions :column="2" border>
                    <el-descriptions-item label="总数据量">{{ importResult.totalCount }}</el-descriptions-item>
                    <el-descriptions-item label="成功导入">{{ importResult.successCount }}</el-descriptions-item>
                    <el-descriptions-item label="导入失败">{{ importResult.failureCount }}</el-descriptions-item>
                    <el-descriptions-item label="导入成功率">{{ (importResult.successCount / importResult.totalCount * 100).toFixed(1) }}%</el-descriptions-item>
                </el-descriptions>

                <div v-if="importResult.errors && importResult.errors.length > 0" class="error-details">
                    <h4>错误详情：</h4>
                    <el-table :data="importResult.errors" size="small" max-height="200">
                        <el-table-column prop="row" label="行号" width="80" />
                        <el-table-column prop="error" label="错误信息" />
                    </el-table>
                </div>
            </div>

            <template #footer>
                <span class="dialog-footer">
                    <el-button @click="importDialogVisible = false">关闭</el-button>
                    <el-button type="primary" @click="confirmImport" :loading="importing">
                        开始导入
                    </el-button>
                </span>
            </template>
        </el-dialog>
    </div>
</template>

<script>
import { UserFilled, Avatar, Finished } from '@element-plus/icons-vue';
import { getPersonnelByPage, addPerson, updatePerson, deletePerson, batchImportOperationStaff, exportOperationStaff } from '@/api/WorkTrack';

export default {
    name: "WorkTrack",
    components: {
        UserFilled,
        Avatar,
        Finished,
    },
    data() {
        return {
            searchForm: {
                name: "",
                workStatus: "",
                accountStatus: ""
            },
            personnel: [],
            loading: false,
            importDialogVisible: false,
            importing: false,
            selectedFile: null,
            importResult: null
        };
    },
    computed: {
        totalPersonnel() {
            return this.personnel.length;
        },
        activePersonnel() {
            return this.personnel.filter(p => p.accountStatus === 'active').length;
        },
        availablePersonnel() {
            return this.personnel.filter(p => p.accountStatus === 'active' && p.workStatus === 'available').length;
        },
        filteredPersonnel() {
            let personnel = this.personnel;

            if (this.searchForm.name) {
                personnel = personnel.filter(p => p.name && p.name.includes(this.searchForm.name));
            }

            if (this.searchForm.workStatus) {
                personnel = personnel.filter(p => p.workStatus === this.searchForm.workStatus);
            }

            if (this.searchForm.accountStatus) {
                personnel = personnel.filter(p => p.accountStatus === this.searchForm.accountStatus);
            }

            return personnel;
        }
    },
    mounted() {
        this.fetchPersonnel();
    },
    methods: {
        // Excel导入相关方法
        showImportDialog() {
            this.importDialogVisible = true;
        },

        handleFileChange(file) {
            this.selectedFile = file.raw;
            this.importResult = null;
        },

        handleExceed() {
            this.$message.warning('只能选择一个文件');
        },

        async confirmImport() {
            if (!this.selectedFile) {
                this.$message.warning('请先选择要导入的Excel文件');
                return;
            }

            this.importing = true;
            try {
                const response = await batchImportOperationStaff(this.selectedFile);
                if (response.code === 200) {
                    this.importResult = response.data;
                    this.$message.success('导入完成');
                    // 刷新列表
                    await this.fetchPersonnel();
                } else {
                    this.$message.error(response.message || '导入失败');
                }
            } catch (error) {
                console.error('导入失败:', error);
                this.$message.error('导入失败: ' + (error.message || '未知错误'));
            } finally {
                this.importing = false;
            }
        },

        downloadTemplate() {
            // 创建CSV模板数据
            const templateData = [
                ['姓名', '手机号', '员工编号', '分配区域', '工作状态', '账户状态'],
                ['张三', '13800138000', 'OPS001', '北京市海淀区', '可用', '活跃'],
                ['李四', '13900139000', 'OPS002', '北京市朝阳区', '可用', '活跃'],
                ['王五', '15000150000', 'OPS003', '北京市西城区', '忙碌', '活跃']
            ];

            // 转换为CSV格式
            const csvContent = templateData.map(row => row.join(',')).join('\n');

            // 添加UTF-8 BOM以支持中文
            const BOM = '\uFEFF';
            const csvBlob = new Blob([BOM + csvContent], { type: 'text/csv;charset=utf-8;' });

            // 创建下载链接
            const link = document.createElement('a');
            const url = URL.createObjectURL(csvBlob);
            link.setAttribute('href', url);
            link.setAttribute('download', '运维人员导入模板.csv');
            link.style.visibility = 'hidden';
            document.body.appendChild(link);
            link.click();
            document.body.removeChild(link);

            this.$message.success('模板下载成功！');
        },

        resetImportDialog() {
            this.selectedFile = null;
            this.importResult = null;
            this.importing = false;
        },

        async fetchPersonnel() {
            this.loading = true;
            try {
                const response = await getPersonnelByPage();
                // 后端返回的数据结构是 {code: 200, msg: "操作成功", data: [...]}
                this.personnel = response.data || [];
                console.log('获取到的运维人员数据:', this.personnel);
                // 调试：检查第一条数据的工作状态
                if (this.personnel.length > 0) {
                    console.log('第一条人员数据:', this.personnel[0]);
                    console.log('工作状态字段值:', this.personnel[0].workStatus);
                }
            } catch (error) {
                console.error('获取运维人员数据失败:', error);
                this.$message.error('获取运维人员数据失败: ' + (error.message || '未知错误'));
                this.personnel = [];
            } finally {
                this.loading = false;
            }
        },
        getWorkStatusText(workStatus) {
            const statusMap = {
                'available': '可用',
                'busy': '忙碌',
                'off_duty': '下班',
                'on_duty': '值班',
                'null': '未知',
                null: '未知',
                undefined: '未知'
            };
            return statusMap[workStatus] || '未知';
        },
        getWorkStatusTagType(workStatus) {
            const typeMap = {
                'available': 'success',
                'busy': 'warning',
                'off_duty': 'info',
                'on_duty': 'primary',
                'null': 'info',
                null: 'info',
                undefined: 'info'
            };
            return typeMap[workStatus] || 'info';
        },
        getAccountStatusText(accountStatus) {
            const statusMap = {
                'active': '活跃',
                'inactive': '非活跃',
                'banned': '已禁用',
                'suspended': '已暂停',
                'null': '未知',
                null: '未知',
                undefined: '未知'
            };
            return statusMap[accountStatus] || '未知';
        },
        getAccountStatusTagType(accountStatus) {
            const typeMap = {
                'active': 'success',
                'inactive': 'warning',
                'banned': 'danger',
                'suspended': 'warning',
                'null': 'info',
                null: 'info',
                undefined: 'info'
            };
            return typeMap[accountStatus] || 'info';
        },
        async deletePerson(person) {
            try {
                await this.$confirm(`确定要删除人员 ${person.name} 吗？`, '提示', {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    type: 'warning'
                });

                await deletePerson(person.staffId);
                this.$message.success('删除成功');
                await this.fetchPersonnel();
            } catch (error) {
                if (error !== 'cancel') {
                    console.error('删除人员失败:', error);
                    this.$message.error('删除人员失败: ' + (error.message || '未知错误'));
                }
            }
        },
        async exportData() {
            try {
                this.loading = true;

                // 构建查询参数
                const params = {};
                if (this.searchForm.workStatus) {
                    params.workStatus = this.searchForm.workStatus;
                }
                if (this.searchForm.accountStatus) {
                    params.accountStatus = this.searchForm.accountStatus;
                }

                // 调用导出接口
                const response = await exportOperationStaff(params);

                // 创建下载链接
                const blob = new Blob([response.data], {
                    type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
                });

                // 从响应头获取文件名，如果没有则使用默认名称
                const contentDisposition = response.headers['content-disposition'];
                let fileName = '运维人员数据.xlsx';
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
                link.setAttribute('download', fileName);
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

<style lang="scss" scoped>
.work-track-container {
    padding: 20px;

    .summary-cards {
        margin-bottom: 20px;
    }

    .card-content {
        display: flex;
        align-items: center;
    }

    .card-icon {
        font-size: 48px;
        margin-right: 20px;
        color: #409EFF;
    }

    .card-text {
        .card-title {
            font-size: 16px;
            color: #909399;
        }
        .card-value {
            font-size: 24px;
            font-weight: bold;
        }
    }

    .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        font-weight: bold;
    }

    .search-filter {
        margin-bottom: 20px;
    }

    .danger-btn {
        color: #f56c6c;

        &:hover {
            color: #f78989;
        }
    }

    .import-instructions {
        margin-bottom: 20px;
        padding: 15px;
        background-color: #f0f9ff;
        border-radius: 4px;
        border-left: 4px solid #409eff;

        h3 {
            margin: 0 0 15px 0;
            color: #303133;
        }

        p {
            margin: 10px 0;
            line-height: 1.6;
            color: #606266;
        }

        ul {
            margin: 10px 0;
            padding-left: 20px;
        }

        li {
            margin: 5px 0;
            color: #606266;
        }
    }

    .import-result {
        margin-top: 20px;

        h3, h4 {
            color: #303133;
            margin-bottom: 10px;
        }

        .error-details {
            margin-top: 15px;
        }
    }
}
</style>
