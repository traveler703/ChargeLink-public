<template>
    <div class="battery-container">
        <el-card shadow="never">
            <template #header>
                <div class="card-header">
                    <span>电池管理</span>
                    <div class="header-actions">
                        <el-button type="primary" @click="showAddDialog">新增电池</el-button>
                        <el-button type="success" @click="showImportDialog">批量导入</el-button>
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
                            <el-form-item label="电池类型">
                                <el-input v-model="searchForm.batteryType" placeholder="输入电池类型" clearable />
                            </el-form-item>
                        </el-col>
                        <el-col :span="8">
                            <el-form-item label="状态">
                                <el-select v-model="searchForm.status" placeholder="选择状态" clearable style="width: 100%">
                                    <el-option label="尚未入库" value="not_in_stock" />
                                    <el-option label="在库" value="in_stock" />
                                    <el-option label="在柜" value="in_cabinet" />
                                    <el-option label="使用中" value="in_use" />
                                    <el-option label="充电中" value="charging" />
                                    <el-option label="已退役" value="retired" />
                                    <el-option label="维修中" value="maintenance" />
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
            <el-table :data="safeBatteries" style="width: 100%" v-loading="loading">
                <el-table-column prop="batteryId" label="电池ID" width="105" />
                <el-table-column prop="batteryType" label="电池类型" width="185" show-overflow-tooltip />
                <el-table-column prop="manufactureDate" label="生产日期" width="130">
                    <template #default="scope">
                        {{ formatDate(scope?.row?.manufactureDate) }}
                    </template>
                </el-table-column>
                <el-table-column prop="purchaseDate" label="采购日期" width="130">
                    <template #default="scope">
                        {{ formatDate(scope?.row?.purchaseDate) }}
                    </template>
                </el-table-column>
                <el-table-column prop="initialCapacity" label="初始容量(Ah)" width="110" align="center">
                    <template #default="scope">
                        {{ scope?.row?.initialCapacity }}
                    </template>
                </el-table-column>
                <el-table-column prop="currentHealthPercentage" label="健康度" width="100" align="center">
                    <template #default="scope">
                        <el-tag :type="getHealthTagType(scope?.row?.currentHealthPercentage)">
                            {{ scope?.row?.currentHealthPercentage }}%
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="totalCycles" label="循环次数" width="100" align="center" />
                <el-table-column label="状态" width="100">
                    <template #default="scope">
                        <el-tag :type="getStatusTagType(scope?.row?.status)">
                            {{ getStatusText(scope?.row?.status) }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="lastMaintenanceDate" label="最后维护" width="160">
                    <template #default="scope">
                        {{ formatTime(scope?.row?.lastMaintenanceDate) }}
                    </template>
                </el-table-column>
                <el-table-column label="操作" width="150" fixed="right">
                    <template #default="scope">
                        <el-button type="text" @click="viewDetail(scope?.row)">查看</el-button>
                        <el-button type="text" class="danger-btn" @click="deleteBattery(scope?.row)">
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
        <el-dialog v-model="batteryDialogVisible" :title="editingBattery ? '编辑电池' : '新增电池'" width="600px">
            <el-form ref="batteryFormRef" :model="batteryForm" :rules="batteryRules" label-width="120px">
                <el-form-item label="电池类型" prop="batteryTypeId">
                    <el-select 
                        v-model="batteryForm.batteryTypeId" 
                        placeholder="请选择电池类型" 
                        style="width: 100%"
                        filterable
                        @change="handleBatteryTypeChange"
                    >
                        <el-option
                            v-for="type in batteryTypes"
                            :key="type.id"
                            :label="type.type"
                            :value="type.id"
                        />
                    </el-select>
                </el-form-item>

                <el-form-item label="生产日期" prop="manufactureDate">
                    <el-date-picker v-model="batteryForm.manufactureDate" type="date" placeholder="选择生产日期"
                        value-format="YYYY-MM-DD" style="width: 100%" />
                </el-form-item>

                <el-form-item label="采购日期" prop="purchaseDate">
                    <el-date-picker v-model="batteryForm.purchaseDate" type="date" placeholder="选择采购日期"
                        value-format="YYYY-MM-DD" style="width: 100%" />
                </el-form-item>

                <el-form-item label="初始容量(Ah)" prop="initialCapacity">
                    <el-input v-model.number="batteryForm.initialCapacity" type="number" placeholder="请输入初始容量" />
                </el-form-item>

                <el-form-item label="健康度(%)" prop="currentHealthPercentage">
                    <el-input v-model.number="batteryForm.currentHealthPercentage" type="number" placeholder="请输入健康度">
                        <template #append>%</template>
                    </el-input>
                </el-form-item>

                <!-- 新增电池时需要管理员ID -->
                <el-form-item v-if="!editingBattery" label="管理员ID" prop="managerId">
                    <el-input v-model.number="batteryForm.managerId" type="number" placeholder="请输入管理员ID" disabled />
                    <div class="form-tip">已从本地读取管理员ID</div>
                </el-form-item>
            </el-form>

            <template #footer>
                <span class="dialog-footer">
                    <el-button @click="batteryDialogVisible = false">取消</el-button>
                    <el-button type="primary" @click="saveBattery">保存</el-button>
                </span>
            </template>
        </el-dialog>

        <!-- 批量导入对话框 -->
        <el-dialog v-model="importDialogVisible" title="批量导入电池" width="600px">
            <div class="import-guide">
                <h4>导入说明：</h4>
                <p>1. 请下载模板文件，按照模板格式填写数据</p>
                <p>2. 支持导入的列：电池类型、生产日期、采购日期、初始容量、健康度</p>
                <p>3. 生产日期和采购日期格式：YYYY-MM-DD</p>
                <p>4. 初始容量和健康度请填写数字</p>
                <p>5. 每次最多导入1000条记录</p>
            </div>

            <div class="import-actions">
                <el-button type="primary" @click="downloadTemplate">下载模板</el-button>
                <el-upload
                    ref="uploadRef"
                    class="upload-demo"
                    action=""
                    :auto-upload="false"
                    :show-file-list="true"
                    :on-change="handleFileChange"
                    :before-upload="beforeUpload"
                    accept=".xlsx,.xls"
                >
                    <el-button type="success">选择Excel文件</el-button>
                </el-upload>
            </div>

            <div v-if="importData.length > 0" class="import-preview">
                <h4>预览数据 (共 {{ importData.length }} 条)</h4>
                <el-table :data="importData.slice(0, 5)" height="200" border>
                    <el-table-column prop="batteryType" label="电池类型" />
                    <el-table-column prop="manufactureDate" label="生产日期" />
                    <el-table-column prop="purchaseDate" label="采购日期" />
                    <el-table-column prop="initialCapacity" label="初始容量" />
                    <el-table-column prop="currentHealthPercentage" label="健康度(%)" />
                </el-table>
                <div v-if="importData.length > 5" class="preview-tip">
                    仅显示前5条数据，共 {{ importData.length }} 条
                </div>
            </div>

            <template #footer>
                <span class="dialog-footer">
                    <el-button @click="importDialogVisible = false">取消</el-button>
                    <el-button type="primary" :loading="importLoading" @click="handleImport" :disabled="importData.length === 0">
                        {{ importLoading ? '导入中...' : '开始导入' }}
                    </el-button>
                </span>
            </template>
        </el-dialog>

        <!-- 详情对话框 -->
        <el-dialog v-model="detailDialogVisible" title="电池详情" width="700px">
            <el-descriptions :column="2" border>
                <el-descriptions-item label="电池ID">{{ currentBattery.batteryId }}</el-descriptions-item>
                <el-descriptions-item label="电池类型">{{ currentBattery.batteryType }}</el-descriptions-item>
                <el-descriptions-item label="生产日期">{{ formatDate(currentBattery.manufactureDate)
                    }}</el-descriptions-item>
                <el-descriptions-item label="采购日期">{{ formatDate(currentBattery.purchaseDate) }}</el-descriptions-item>
                <el-descriptions-item label="初始容量">{{ currentBattery.initialCapacity }} Ah</el-descriptions-item>
                <el-descriptions-item label="健康度">
                    <el-tag :type="getHealthTagType(currentBattery.currentHealthPercentage)">
                        {{ currentBattery.currentHealthPercentage }}%
                    </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="循环次数">{{ currentBattery.totalCycles }}</el-descriptions-item>
                <el-descriptions-item label="状态">
                    <el-tag :type="getStatusTagType(currentBattery.status)">
                        {{ getStatusText(currentBattery.status) }}
                    </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="最后维护时间">
                    {{ formatTime(currentBattery.lastMaintenanceDate) || '无' }}
                </el-descriptions-item>
                <el-descriptions-item label="最后循环更新时间">
                    {{ formatTime(currentBattery.lastCycleIncrementTime) || '无' }}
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
    getBatteriesByPage,
    addBattery,
    updateBattery,
    deleteBattery
} from "@/api/battery";
import { getAllBatteryTypes } from "@/api/batteryType";
import * as XLSX from "xlsx";

export default {
    name: "Battery",
    data() {
        return {
            // 搜索表单
            searchForm: {
                batteryId: "",
                batteryType: "",
                status: ""
            },

            // 表格数据
            batteries: [],
            loading: false,
            currentPage: 1,
            pageSize: 10,
            totalRecords: 0,

            // 对话框控制
            batteryDialogVisible: false,
            detailDialogVisible: false,
            importDialogVisible: false,

            // 表单数据
            editingBattery: null,
            currentBattery: {},
            batteryForm: {
                batteryTypeId: null,
                batteryType: "",
                manufactureDate: "",
                purchaseDate: "",
                initialCapacity: "",
                currentHealthPercentage: 100,
                managerId: null  // 登录后从本地管理员ID填充
            },
            // 电池类型列表
            batteryTypes: [],

            // 批量导入相关
            importLoading: false,
            importData: [],
            selectedFile: null,

            // 表单验证规则
            batteryRules: {
                batteryTypeId: [
                    { required: true, message: "请选择电池类型", trigger: "change" }
                ],
                manufactureDate: [
                    { required: true, message: "请选择生产日期", trigger: "change" }
                ],
                purchaseDate: [
                    { required: true, message: "请选择采购日期", trigger: "change" }
                ],
                initialCapacity: [
                    { required: true, message: "请输入初始容量", trigger: "blur" },
                    { type: "number", message: "初始容量必须为数字" }
                ],
                currentHealthPercentage: [
                    { required: true, message: "请输入健康度", trigger: "blur" },
                    { type: "number", message: "健康度必须为数字" },
                    { validator: this.validateHealthPercentage, trigger: "blur" }
                ],
                managerId: [
                    { required: true, message: "管理员ID不能为空", trigger: "blur" },
                    { type: "number", message: "管理员ID必须为数字" }
                ]
            }
        };
    },
    computed: {
        // 确保 batteries 始终是数组
        safeBatteries() {
            return Array.isArray(this.batteries) ? this.batteries : [];
        }
    },
    mounted() {
        this.fetchBatteries();
        this.fetchBatteryTypes();
    },
    methods: {
        // 获取电池列表
        async fetchBatteries() {
            this.loading = true;
            try {
                const response = await getBatteriesByPage({
                    pageNum: this.currentPage,
                    pageSize: this.pageSize,
                    batteryId: this.searchForm.batteryId || undefined,
                    batteryType: this.searchForm.batteryType || undefined,
                    status: this.searchForm.status || undefined
                });

                if (response && response.data) {
                    const list = response.data.list;
                    this.batteries = Array.isArray(list) ? list : [];
                    this.totalRecords = response.data.total || 0;
                } else {
                    this.batteries = [];
                    this.totalRecords = 0;
                }
            } catch (error) {
                console.error("获取电池列表失败:", error);
                this.$message.error("获取电池列表失败");
                this.batteries = [];
                this.totalRecords = 0;
            } finally {
                this.loading = false;
            }
        },

        // 搜索
        handleSearch() {
            this.currentPage = 1;
            this.fetchBatteries();
        },

        // 重置搜索
        resetSearch() {
            this.searchForm = {
                batteryId: "",
                batteryType: "",
                status: ""
            };
            this.currentPage = 1;
            this.fetchBatteries();
        },

        // 分页处理
        handleSizeChange(val) {
            this.pageSize = val;
            this.currentPage = 1;
            this.fetchBatteries();
        },

        handleCurrentChange(val) {
            this.currentPage = val;
            this.fetchBatteries();
        },

        // 状态显示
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
        },

        // 健康度标签类型
        getHealthTagType(health) {
            if (health >= 90) return 'success';
            if (health >= 80) return 'primary';
            if (health >= 70) return 'warning';
            if (health >= 60) return 'danger';
            return 'danger';
        },

        // 时间格式化
        formatDate(date) {
            if (!date) return "-";
            const d = new Date(date);
            const year = d.getFullYear();
            const month = String(d.getMonth() + 1).padStart(2, '0');
            const day = String(d.getDate()).padStart(2, '0');
            return `${year}年${month}月${day}日`;
        },

        formatTime(time) {
            if (!time) return "-";
            return new Date(time).toLocaleString();
        },

        // 健康度验证
        validateHealthPercentage(rule, value, callback) {
            if (value === '') {
                callback(new Error('请输入健康度'));
            } else if (value < 0 || value > 100) {
                callback(new Error('健康度必须在0-100之间'));
            } else {
                callback();
            }
        },

        // 获取电池类型列表
        async fetchBatteryTypes() {
            try {
                const response = await getAllBatteryTypes();
                if (response && response.data) {
                    this.batteryTypes = response.data || [];
                }
            } catch (error) {
                console.error("获取电池类型列表失败:", error);
                this.$message.error("获取电池类型列表失败");
            }
        },

        // 电池类型选择变化处理
        handleBatteryTypeChange(batteryTypeId) {
            const selectedType = this.batteryTypes.find(type => type.id === batteryTypeId);
            if (selectedType) {
                this.batteryForm.batteryType = selectedType.type;
            }
        },

        // 显示新增对话框
        showAddDialog() {
            this.editingBattery = null;
            this.batteryForm = {
                batteryTypeId: null,
                batteryType: "",
                manufactureDate: "",
                purchaseDate: "",
                initialCapacity: "",
                currentHealthPercentage: 100,
                managerId: (this.$store?.getters['user/adminId']) || (JSON.parse(localStorage.getItem('operationStaff')||'null')?.adminId) || 1
            };
            this.batteryDialogVisible = true;
            this.$nextTick(() => {
                this.$refs.batteryFormRef?.clearValidate();
            });
        },

        // 显示导入对话框
        showImportDialog() {
            this.importDialogVisible = true;
            this.importData = [];
            this.selectedFile = null;
            if (this.$refs.uploadRef) {
                this.$refs.uploadRef.clearFiles();
            }
        },

        // 下载模板（生成 xlsx 文件）
        async downloadTemplate() {
            try {
                const headers = [
                    ["电池类型", "生产日期", "采购日期", "初始容量", "健康度"]
                ];
                const examples = [
                    ["锂电池48V20Ah", "2024-01-01", "2024-01-15", 20, 95],
                    ["锂电池48V30Ah", "2024-02-01", "2024-02-20", 30, 92]
                ];
                const ws = XLSX.utils.aoa_to_sheet([...headers, ...examples]);
                const wb = XLSX.utils.book_new();
                XLSX.utils.book_append_sheet(wb, ws, "模板");
                const wbout = XLSX.write(wb, { bookType: "xlsx", type: "array" });
                const blob = new Blob([wbout], { type: "application/octet-stream" });
                const url = URL.createObjectURL(blob);
                const a = document.createElement("a");
                a.href = url;
                a.download = `电池导入模板_${Date.now()}.xlsx`;
                document.body.appendChild(a);
                a.click();
                document.body.removeChild(a);
                URL.revokeObjectURL(url);
                this.$message.success("模板已下载(XLSX)");
            } catch (e) {
                console.error("模板下载失败:", e);
                this.$message.error(`模板下载失败: ${e.message || "未知错误"}`);
            }
        },

        // 文件选择处理
        handleFileChange(file) {
            this.selectedFile = file;
            this.parseExcelFile(file.raw);
        },

        // 解析Excel文件
        async parseExcelFile(file) {
            try {
                const arrayBuffer = await file.arrayBuffer();
                const workbook = XLSX.read(arrayBuffer, { type: "array" });
                const firstSheetName = workbook.SheetNames[0];
                const sheet = workbook.Sheets[firstSheetName];
                const rawRows = XLSX.utils.sheet_to_json(sheet, { defval: "" });

                if (!rawRows || rawRows.length === 0) {
                    this.importData = [];
                    this.$message.warning("Excel中没有可解析的数据");
                    return;
                }

                const mapped = [];
                const warnings = [];

                const normalizeDate = (v) => {
                    if (!v) return "";
                    if (typeof v === "number") {
                        const date = XLSX.SSF.parse_date_code(v);
                        if (!date) return "";
                        const m = String(date.m).padStart(2, "0");
                        const d = String(date.d).padStart(2, "0");
                        return `${date.y}-${m}-${d}`;
                    }
                    const s = String(v).trim().replace(/\//g, "-");
                    const m = s.match(/^(\d{4})-(\d{1,2})-(\d{1,2})$/);
                    if (!m) return "";
                    const mm = String(m[2]).padStart(2, "0");
                    const dd = String(m[3]).padStart(2, "0");
                    return `${m[1]}-${mm}-${dd}`;
                };

                const toNumber = (v) => {
                    if (v === null || v === undefined || v === "") return NaN;
                    const n = Number(v);
                    return Number.isFinite(n) ? n : NaN;
                };

                for (let i = 0; i < rawRows.length; i++) {
                    const row = rawRows[i];
                    const obj = {
                        batteryType: row["batteryType"] ?? row["电池类型"] ?? "",
                        manufactureDate: normalizeDate(row["manufactureDate"] ?? row["生产日期"] ?? ""),
                        purchaseDate: normalizeDate(row["purchaseDate"] ?? row["采购日期"] ?? ""),
                        initialCapacity: toNumber(row["初始容量"] ?? row["initialCapacity"]),
                        currentHealthPercentage: toNumber(row["健康度"] ?? row["currentHealthPercentage"])
                    };

                    const errors = [];
                    if (!obj.batteryType) errors.push("电池类型必填");
                    if (!obj.manufactureDate) errors.push("生产日期格式应为 YYYY-MM-DD");
                    if (!obj.purchaseDate) errors.push("采购日期格式应为 YYYY-MM-DD");
                    if (!Number.isFinite(obj.initialCapacity)) errors.push("初始容量必须为数字");
                    if (!Number.isFinite(obj.currentHealthPercentage)) errors.push("健康度必须为数字");
                    if (Number.isFinite(obj.currentHealthPercentage) && (obj.currentHealthPercentage < 0 || obj.currentHealthPercentage > 100)) {
                        errors.push("健康度需在 0-100 之间");
                    }

                    if (errors.length) {
                        warnings.push(`第 ${i + 2} 行: ${errors.join("；")}`);
                        continue;
                    }
                    mapped.push(obj);
                    if (mapped.length >= 1000) break;
                }

                this.importData = mapped;
                if (warnings.length) {
                    this.$message.warning(`部分行已忽略：\n${warnings.slice(0, 5).join("\n")}${warnings.length > 5 ? "\n..." : ""}`);
                }
                if (mapped.length === 0) {
                    this.$message.error("没有可导入的有效数据，请检查模板与数据格式");
                }
            } catch (error) {
                this.$message.error("解析Excel文件失败");
                console.error("解析Excel失败:", error);
            }
        },

        // 上传前验证
        beforeUpload(file) {
            const mime = file.type || "";
            const name = file.name || "";
            const isExcel = mime === 'application/vnd.ms-excel' ||
                            mime === 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' ||
                            name.endsWith('.xls') || name.endsWith('.xlsx');
            if (!isExcel) {
                this.$message.error('只能上传Excel文件!');
                return false;
            }
            return true;
        },

        // 处理导入
        async handleImport() {
            if (this.importData.length === 0) {
                this.$message.warning("请先选择Excel文件");
                return;
            }

            this.importLoading = true;
            try {
                // 确保电池类型列表已加载
                if (this.batteryTypes.length === 0) {
                    await this.fetchBatteryTypes();
                }

                const adminId = (this.$store?.getters['user/adminId']) || (JSON.parse(localStorage.getItem('operationStaff')||'null')?.adminId) || 1;
                let successCount = 0;
                let failCount = 0;

                for (const item of this.importData) {
                    try {
                        // 根据电池类型名称查找对应的ID
                        const batteryType = this.batteryTypes.find(type => type.type === item.batteryType);
                        if (!batteryType) {
                            console.warn(`未找到电池类型: ${item.batteryType}`);
                            failCount++;
                            continue;
                        }

                        const batteryData = {
                            batteryTypeId: batteryType.id,
                            batteryType: batteryType.type,
                            manufactureDate: item.manufactureDate,
                            purchaseDate: item.purchaseDate,
                            initialCapacity: item.initialCapacity,
                            currentHealthPercentage: item.currentHealthPercentage,
                            managerId: adminId
                        };
                        await addBattery(batteryData);
                        successCount++;
                    } catch (error) {
                        console.error(`导入电池失败:`, item, error);
                        failCount++;
                    }
                }
                
                if (successCount > 0) {
                    this.$message.success(`成功导入 ${successCount} 条电池数据${failCount > 0 ? `，失败 ${failCount} 条` : ''}`);
                } else {
                    this.$message.error(`导入失败，共 ${failCount} 条数据无法导入`);
                }
                this.importDialogVisible = false;
                this.fetchBatteries();
            } catch (error) {
                this.$message.error("导入失败");
                console.error("导入失败:", error);
            } finally {
                this.importLoading = false;
            }
        },

        // 查看详情
        viewDetail(battery) {
            if (!battery) {
                this.$message.warning("电池数据不存在");
                return;
            }
            this.currentBattery = { ...battery };
            this.detailDialogVisible = true;
        },

        // 删除电池
        deleteBattery(battery) {
            if (!battery || !battery.batteryId) {
                this.$message.warning("电池数据不存在");
                return;
            }
            this.$confirm(`确定要删除电池"${battery.batteryId}"吗？`, "提示", {
                confirmButtonText: "确定",
                cancelButtonText: "取消",
                type: "warning"
            }).then(async () => {
                try {
                    await deleteBattery(battery.batteryId);
                    this.$message.success("电池删除成功");
                    this.fetchBatteries();
                } catch (error) {
                    this.$message.error("删除电池失败");
                }
            }).catch(() => {
                this.$message.info("已取消删除");
            });
        },

        // 保存电池
        async saveBattery() {
            this.$refs.batteryFormRef.validate(async (valid) => {
                if (valid) {
                    try {
                        if (this.editingBattery) {
                            // 编辑电池 - 不需要managerId
                            await updateBattery(this.editingBattery.batteryId, this.batteryForm);
                            this.$message.success("电池更新成功");
                        } else {
                            // 新增电池 - 需要managerId
                            const addData = {
                                ...this.batteryForm,
                                managerId: (this.$store?.getters['user/adminId']) || (JSON.parse(localStorage.getItem('operationStaff')||'null')?.adminId) || 1
                            };
                            await addBattery(addData);
                            this.$message.success("电池添加成功");
                        }
                        this.batteryDialogVisible = false;
                        this.fetchBatteries();
                    } catch (error) {
                        this.$message.error(this.editingBattery ? "更新电池失败" : "添加电池失败");
                    }
                }
            });
        },

    }
};
</script>

<style lang="scss" scoped>
.battery-container {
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

    .form-tip {
        font-size: 12px;
        color: #909399;
        margin-top: 4px;
    }

    .import-guide {
        background: #f8f9fa;
        padding: 15px;
        border-radius: 4px;
        margin-bottom: 20px;

        h4 {
            margin: 0 0 10px 0;
            color: #333;
        }

        p {
            margin: 5px 0;
            color: #666;
            font-size: 14px;
        }
    }

    .import-actions {
        display: flex;
        gap: 10px;
        margin-bottom: 20px;
    }

    .import-preview {
        h4 {
            margin: 0 0 10px 0;
            color: #333;
        }
    }

    .preview-tip {
        font-size: 12px;
        color: #909399;
        text-align: center;
        margin-top: 10px;
    }
}

:deep(.el-descriptions) {
    margin-bottom: 20px;
}

:deep(.upload-demo) {
    .el-upload {
        display: inline-block;
    }
}
</style>