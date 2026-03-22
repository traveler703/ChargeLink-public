<template>
  <div class="station-list-container">
    <el-card shadow="never">
      <div class="header">
        <span class="title">站点列表</span>
        <div class="actions">
          <el-button type="success" size="small" @click="openAddStationDialog">新增站点</el-button>
          <el-button type="danger" size="small" @click="openDeleteStationDialog">删除站点</el-button>
          <el-button :loading="loading" type="primary" link @click="refresh">刷新</el-button>
        </div>
      </div>

      <!-- 筛选区域 -->
      <div class="filter-container">
        <el-form :inline="true" :model="filterForm" class="filter-form">
          <el-form-item label="搜索">
            <el-input
              v-model="filterForm.keyword"
              placeholder="请输入站点名称或地址"
              clearable
              style="width: 250px;"
              @keyup.enter="handleSearch"
            >
              <template #append>
                <el-button icon="Search" type="primary" @click="handleSearch" />
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="站点类型">
            <el-select v-model="filterForm.stationType" placeholder="全部" clearable style="width: 100px;">
              <el-option label="全部" value="" />
              <el-option label="综合" value="integrated" />
              <el-option label="仅充电" value="charging_only" />
              <el-option label="仅换电" value="swap_only" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="filterForm.status" placeholder="全部" clearable style="width: 120px;">
              <el-option label="全部" value="" />
              <el-option label="正常运营" value="operational" />
              <el-option label="暂停运营" value="suspended" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleFilter">筛选</el-button>
            <el-button @click="resetFilter">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-row :gutter="16">
        <template v-if="stations.length">
          <el-col
            v-for="station in stations"
            :key="station.stationId"
            :xl="8"
            :lg="8"
            :md="12"
            :sm="24"
            :xs="24"
            class="card-col"
          >
            <el-card shadow="hover" class="station-card">
              <div class="card-header">
                <div class="station-name">
                  {{ station.stationName || "-" }}
                </div>
                <div class="card-tags">
                  <el-tag :type="statusTagType(station.status)" size="small">
                    {{ renderStatus(station.status) }}
                  </el-tag>
                  <el-tag :type="stationTypeTagType(station.stationType)" size="small" class="station-type-tag">
                    {{ renderStationType(station.stationType) }}
                  </el-tag>
                </div>
              </div>
              <div class="card-body">
                <div class="item">
                  <span class="label">站点ID：</span>
                  <span class="value">{{ station.stationId }}</span>
                </div>
                <div class="item">
                  <span class="label">充电桩状态：</span>
                  <span class="value">
                    {{ pileStatsByStation[station.stationId]?.available || 0 }}/{{ pileStatsByStation[station.stationId]?.total || 0 }}
                  </span>
                </div>
                <div class="item">
                  <span class="label">换电柜状态：</span>
                  <span class="value">
                    {{ cabinetStatsByStation[station.stationId]?.available || 0 }}/{{ cabinetStatsByStation[station.stationId]?.total || 0 }}
                  </span>
                </div>
              </div>
              <div class="card-actions">
                <el-button size="small" type="primary" @click="openDetail(station)">
                  查看详情
                </el-button>
              </div>
            </el-card>
          </el-col>
        </template>
        <template v-else>
          <el-col :span="24">
            <el-empty :image-size="120" description="暂无数据" />
          </el-col>
        </template>
      </el-row>

      <!-- 分页组件 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[9, 18, 27, 36]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="detailVisible" title="站点详情" width="640px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="站点ID">{{ selectedStation?.stationId }}</el-descriptions-item>
        <el-descriptions-item label="站点名称">{{ selectedStation?.stationName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <span>{{ renderStatus(selectedStation?.status) }}</span>
          <el-button
            v-if="selectedStation"
            size="small"
            type="primary"
            link
            style="margin-left: 8px"
            @click="toggleStationStatus"
          >
            {{ selectedStation?.status === 'suspended' ? '恢复使用' : '暂停使用' }}
          </el-button>
        </el-descriptions-item>
        <el-descriptions-item label="站点类型">
          {{ renderStationType(selectedStation?.stationType) }}
        </el-descriptions-item>
        <el-descriptions-item label="地址">{{ selectedStation?.locationAddress || "-" }}</el-descriptions-item>
        <el-descriptions-item label="GPS坐标">{{ selectedStation?.gpsCoordinates || "-" }}</el-descriptions-item>
        <el-descriptions-item label="营业时间">{{ selectedStation?.operationHours || "-" }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ selectedStation?.contactPhone || "-" }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatTime(selectedStation?.createdTime) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatTime(selectedStation?.lastUpdated) }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <div class="detail-footer">
          <div class="left-actions">
            <el-button 
              v-if="selectedStation?.stationType !== 'swap_only'" 
              type="primary" 
              @click="openPileManager" 
              :disabled="!selectedStation"
            >
              管理充电桩
            </el-button>
            <el-button 
              v-if="selectedStation?.stationType !== 'charging_only'" 
              type="success" 
              @click="openCabinetManager" 
              :disabled="!selectedStation"
            >
              管理换电柜
            </el-button>
          </div>
          <div class="right-actions">
            <el-button @click="detailVisible = false">关闭</el-button>
          </div>
        </div>
      </template>
    </el-dialog>

    <!-- 新增站点 -->
    <el-dialog v-model="addStationDialogVisible" title="新增站点" width="720px">
      <el-form :model="addStationForm" label-width="140px">
        <el-form-item label="站点名称">
          <el-input v-model="addStationForm.stationName" placeholder="请输入站点名称" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="addStationForm.locationAddress" placeholder="请输入地址" />
        </el-form-item>
        <el-form-item label="站点类型">
          <el-select v-model="addStationForm.stationType" placeholder="请选择">
            <el-option label="综合" value="integrated" />
            <el-option label="仅充电" value="charging_only" />
            <el-option label="仅换电" value="swap_only" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="addStationForm.status">
            <el-option label="正常运营" value="operational" />
            <el-option label="暂停运营" value="suspended" />
          </el-select>
        </el-form-item>
        <el-form-item label="营业时间">
          <el-time-picker
            v-model="addStationForm.operationHours"
            is-range
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            format="HH:mm"
            value-format="HH:mm"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="addStationForm.contactPhone" placeholder="请输入电话" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addStationDialogVisible=false">取消</el-button>
        <el-button type="primary" :loading="addingStation" @click="submitAddStation">提交</el-button>
      </template>
    </el-dialog>

    <!-- 删除站点 -->
    <el-dialog v-model="deleteStationDialogVisible" title="删除站点" width="720px">
      <template #header>
        <div class="dialog-header">
          <span class="dialog-title">删除站点</span>
          <div class="dialog-actions">
            <el-button
              size="small"
              type="danger"
              :loading="deletingStations"
              :disabled="selectedStationIdsForDelete.length===0 || deletingStations"
              @click="batchDeleteStations"
            >
              删除
            </el-button>
          </div>
        </div>
      </template>
      <el-table
        :data="stations"
        border
        style="width: 100%"
        row-key="stationId"
        :reserve-selection="true"
        @selection-change="onDeleteSelectionChange"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column prop="stationId" label="站点ID" min-width="120" />
        <el-table-column prop="stationName" label="站点名称" min-width="200" />
      </el-table>
      <template #footer>
        <el-button @click="deleteStationDialogVisible=false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 充电桩管理弹窗 -->
    <el-dialog
      v-model="pileDialogVisible"
      :title="`管理充电桩 - 站点 ${selectedStation?.stationName || ''} (#${selectedStation?.stationId || ''})`"
      width="1000px"
      top="6vh"
    >
      <template #header>
        <div class="dialog-header">
          <span class="dialog-title">管理充电桩</span>
          <div class="dialog-actions">
            <el-button size="small" type="success" @click="openAddPileForm">新增</el-button>
            <el-button size="small" type="danger" :disabled="selectedPileIds.length===0" @click="batchDeletePiles">删除</el-button>
          </div>
        </div>
      </template>
      <el-table
        :data="pilesOfSelectedStation"
        style="width: 100%"
        border
        row-key="deviceId"
        :reserve-selection="true"
        @selection-change="onPileSelectionChange"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column
          v-for="col in pileColumns"
          :key="col"
          :prop="col"
          :label="getPileColumnLabel(col)"
          show-overflow-tooltip
          min-width="120"
        >
          <template #default="{ row }">
            <span v-if="col !== 'qrcode'">{{ formatPileColumnValue(col, row[col]) }}</span>
            <span v-else-if="row[col]" class="qrcode-link" @click="showQRCode(row[col])">{{ row[col] }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="togglePileStatus(row)">
              {{ row.status === 'suspended' ? '恢复使用' : '暂停使用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="pileDialogVisible=false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 新增充电桩表单 -->
    <el-dialog v-model="addPileDialogVisible" title="新增充电桩" width="560px">
      <el-form :model="addPileForm" label-width="150px">
        <el-form-item label="设备名称">
          <el-input v-model="addPileForm.deviceName" placeholder="如：快充桩A01" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="addPileForm.pileType" placeholder="选择类型">
            <el-option label="快充" value="fast_charging" />
            <el-option label="慢充" value="slow_charging" />
          </el-select>
        </el-form-item>
        <el-form-item label="额定电压(V)">
          <el-input-number v-model="addPileForm.powerLevel" :min="0" :step="0.5" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="addPileForm.status">
            <el-option label="可用" value="available" />
            <el-option label="暂停" value="suspended" />
          </el-select>
        </el-form-item>
        <el-form-item label="额定功率(kW)">
          <el-input-number v-model="addPileForm.currentChargingKw" :min="0" :step="0.5" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addPileDialogVisible=false">取消</el-button>
        <el-button type="primary" :loading="addingPile" @click="submitAddPile">提交</el-button>
      </template>
    </el-dialog>

    <!-- 换电柜管理弹窗 -->
    <el-dialog
      v-model="cabinetDialogVisible"
      :title="`管理换电柜 - 站点 ${selectedStation?.stationName || ''} (#${selectedStation?.stationId || ''})`"
      width="1000px"
      top="6vh"
    >
      <template #header>
        <div class="dialog-header">
          <span class="dialog-title">管理换电柜</span>
          <div class="dialog-actions">
            <el-button size="small" type="success" @click="openAddCabinetForm">新增</el-button>
            <el-button size="small" type="danger" :disabled="selectedCabinetIds.length===0" @click="batchDeleteCabinets">删除</el-button>
          </div>
        </div>
      </template>
      <el-table
        :data="cabinetsOfSelectedStation"
        style="width: 100%"
        border
        row-key="deviceId"
        :reserve-selection="true"
        @selection-change="onCabinetSelectionChange"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column
          v-for="col in cabinetColumns"
          :key="col"
          :prop="col"
          :label="getCabinetColumnLabel(col)"
          show-overflow-tooltip
          min-width="120"
        >
          <template #default="{ row }">
            <span v-if="col !== 'qrcode'">{{ formatCabinetColumnValue(col, row[col]) }}</span>
            <span v-else-if="row[col]" class="qrcode-link" @click="showQRCode(row[col])">{{ row[col] }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="toggleCabinetStatus(row)">
              {{ row.status === 'suspended' ? '恢复使用' : '暂停使用' }}
            </el-button>
            <el-divider direction="vertical" />
            <el-button size="small" type="primary" link @click="openCabinetSlots(row)">
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="cabinetDialogVisible=false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 换电柜槽位详情弹窗 -->
    <el-dialog
      v-model="slotDialogVisible"
      :title="slotDialogTitle"
      width="900px"
      top="8vh"
    >
      <div v-loading="slotLoading" class="slot-grid-wrapper">
        <div v-if="!slotLoading && (!slotRows || slotRows.length === 0)" class="slot-empty">
          暂无槽位数据
        </div>
        <div v-else class="slot-grid">
          <div
            v-for="s in slotRows"
            :key="s.slotId"
            class="slot-item"
          >
            <div
              class="slot-card"
              :class="getSlotCardClass(s)"
              role="button"
              tabindex="0"
              @click="openSlotDetail(s)"
              @keydown.enter.prevent="openSlotDetail(s)"
            >
              <div class="slot-card-inner">
                <div class="slot-card-top">
                  <div class="slot-title">槽位 #{{ s.slotNumber }}</div>
                  <div class="slot-status">{{ getSlotStatusText(s.slotStatus) }}</div>
                </div>
                <div v-if="s.slotStatus === 'occupied'" class="slot-battery-icon" aria-label="电池">
                  <!-- 简单电池图标（SVG） -->
                  <svg viewBox="0 0 64 64" width="34" height="34" focusable="false" aria-hidden="true">
                    <rect x="14" y="18" width="36" height="28" rx="6" ry="6" fill="currentColor" opacity="0.92"></rect>
                    <rect x="50" y="26" width="4" height="12" rx="2" ry="2" fill="currentColor"></rect>
                    <rect x="20" y="24" width="10" height="16" rx="3" ry="3" fill="#ffffff" opacity="0.85"></rect>
                  </svg>
                </div>
              </div>
            </div>
            <div class="slot-id">ID: {{ s.slotId }}</div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="slotDialogVisible=false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 单个槽位详情弹窗（点击槽位卡片） -->
    <el-dialog
      v-model="slotDetailDialogVisible"
      :title="slotDetailDialogTitle"
      width="760px"
      top="10vh"
      destroy-on-close
    >
      <div v-loading="slotDetailLoading">
        <el-descriptions :column="2" border>
          <el-descriptions-item
            v-for="it in slotDetailItems"
            :key="it.key"
            :label="it.label"
          >
            {{ it.value }}
          </el-descriptions-item>
        </el-descriptions>

        <template v-if="slotDetailSlot?.slotStatus === 'occupied'">
          <el-divider content-position="left">电池信息</el-divider>
          <div v-if="batteryDetailLoading" class="slot-battery-loading">电池信息加载中...</div>
          <div v-else-if="!batteryDetail || !batteryDetail.batteryId" class="slot-battery-empty">
            未获取到电池信息
          </div>
          <div v-else>
            <el-descriptions :column="2" border>
              <el-descriptions-item label="电池ID">{{ batteryDetail.batteryId }}</el-descriptions-item>
              <el-descriptions-item label="电池类型">{{ batteryDetail.batteryType }}</el-descriptions-item>
              <el-descriptions-item label="生产日期">{{ formatDate(batteryDetail.manufactureDate) }}</el-descriptions-item>
              <el-descriptions-item label="采购日期">{{ formatDate(batteryDetail.purchaseDate) }}</el-descriptions-item>
              <el-descriptions-item label="初始容量">{{ batteryDetail.initialCapacity }} Ah</el-descriptions-item>
              <el-descriptions-item label="健康度">
                <el-tag :type="getHealthTagType(batteryDetail.currentHealthPercentage)">
                  {{ batteryDetail.currentHealthPercentage }}%
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="循环次数">{{ batteryDetail.totalCycles }}</el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="getBatteryStatusTagType(batteryDetail.status)">
                  {{ getBatteryStatusText(batteryDetail.status) }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="最后维护时间">
                {{ formatTime(batteryDetail.lastMaintenanceDate) || '无' }}
              </el-descriptions-item>
              <el-descriptions-item label="最后循环更新时间">
                {{ formatTime(batteryDetail.lastCycleIncrementTime) || '无' }}
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </template>
      </div>
      <template #footer>
        <el-button @click="slotDetailDialogVisible=false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 新增换电柜表单 -->
    <el-dialog v-model="addCabinetDialogVisible" title="新增换电柜" width="560px">
      <el-form :model="addCabinetForm" label-width="150px">
        <el-form-item label="设备名称">
          <el-input v-model="addCabinetForm.deviceName" placeholder="如：换电柜B01" />
        </el-form-item>
        <el-form-item label="总槽位数">
          <el-input-number v-model="addCabinetForm.totalSlots" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="addCabinetForm.status">
            <el-option label="可用" value="available" />
            <el-option label="暂停" value="suspended" />
          </el-select>
        </el-form-item>
        <el-form-item label="上次电池入柜时间">
          <el-date-picker
            v-model="addCabinetForm.lastRestockTime"
            type="datetime"
            placeholder="选择日期时间"
            style="width: 100%;"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addCabinetDialogVisible=false">取消</el-button>
        <el-button type="primary" :loading="addingCabinet" @click="submitAddCabinet">提交</el-button>
      </template>
    </el-dialog>

    <!-- 二维码显示对话框 -->
    <el-dialog v-model="qrCodeDialogVisible" title="二维码" width="400px" center>
      <div class="qr-code-container">
        <img v-if="qrCodeUrl" :src="qrCodeUrl" alt="二维码" class="qr-code-image" />
        <div v-else class="qr-code-loading">二维码生成中...</div>
      </div>
    </el-dialog>
  </div>
  </template>

<script>
import {
  getChargingStations,
  getChargingStationsByPage,
  searchChargingStations,
  getChargingPiles,
  getSwapCabinets,
  addChargingPile,
  updateChargingPileStatus,
  deleteChargingPile,
  addSwapCabinet,
  updateSwapCabinetStatus,
  deleteSwapCabinet,
  getCabinetSlots,
  getCurrentSlotStorageRecord,
  getBatteryIdBySlotId,
  addSlot,
  deleteCabinetSlots,
  updateStationStatus,
  addStation,
  deleteStation,
} from "@/api/stations";
import { getBatteryById } from "@/api/battery";
import { ElMessageBox, ElOption } from "element-plus";

export default {
  name: "StationList",
  data() {
    return {
      loading: false,
      stations: [],
      piles: [],
      cabinets: [],
      detailVisible: false,
      selectedStation: null,
      // 分页相关
      pagination: {
        currentPage: 1,
        pageSize: 9,
        total: 0,
      },
      // 筛选相关
      filterForm: {
        keyword: "",
        stationType: "",
        status: "",
      },
      // 充电桩管理
      pileDialogVisible: false,
      selectedPileIds: [],
      addPileDialogVisible: false,
      addingPile: false,
      addPileForm: {
        deviceName: "",
        pileType: "fast_charging",
        powerLevel: 0,
        status: "available",
        currentChargingKw: 0,
      },
      // 换电柜管理
      cabinetDialogVisible: false,
      selectedCabinetIds: [],
      addCabinetDialogVisible: false,
      addingCabinet: false,
      addCabinetForm: {
        deviceName: "",
        totalSlots: 0,
        availableSlots: 0,
        status: "available",
        lastRestockTime: null,
      },
      // 槽位详情
      slotDialogVisible: false,
      slotLoading: false,
      slotRows: [],
      slotDialogTitle: "",
      // 单槽位详情（二级弹窗）
      slotDetailDialogVisible: false,
      slotDetailDialogTitle: "",
      slotDetailLoading: false,
      slotDetailSlot: null,
      slotDetailItems: [],
      batteryDetailLoading: false,
      batteryDetail: null,
      // 站点新增/删除
      addStationDialogVisible: false,
      addingStation: false,
      addStationForm: {
        stationName: "",
        locationAddress: "",
        stationType: "integrated",
        status: "operational",
        operationHours: ["00:00", "23:59"],
        contactPhone: "",
      },
      deleteStationDialogVisible: false,
      selectedStationIdsForDelete: [],
      deletingStations: false,
      // 二维码相关
      qrCodeDialogVisible: false,
      qrCodeUrl: "",
    };
  },
  computed: {
    pilesOfSelectedStation() {
      const stationId = this.selectedStation?.stationId;
      if (!stationId) return [];
      return this.piles.filter((p) => p.stationId === stationId);
    },
    cabinetsOfSelectedStation() {
      const stationId = this.selectedStation?.stationId;
      if (!stationId) return [];
      return this.cabinets.filter((c) => c.stationId === stationId);
    },
    pileStatsByStation() {
      const stats = {};
      for (const pile of this.piles) {
        const stationId = pile.stationId;
        if (!stats[stationId]) {
          stats[stationId] = { total: 0, available: 0 };
        }
        stats[stationId].total += 1;
        if (pile.status === "available") stats[stationId].available += 1;
      }
      return stats;
    },
    pileColumns() {
      const rows = this.pilesOfSelectedStation;
      const cols = rows.length ? Object.keys(rows[0]) : [];
      return cols;
    },
    cabinetColumns() {
      const rows = this.cabinetsOfSelectedStation;
      const cols = rows.length ? Object.keys(rows[0]) : [];
      return cols;
    },
    cabinetStatsByStation() {
      const stats = {};
      for (const cab of this.cabinets) {
        const stationId = cab.stationId;
        if (!stats[stationId]) {
          stats[stationId] = { total: 0, available: 0 };
        }
        stats[stationId].total += 1;
        if (cab.status === "available") stats[stationId].available += 1;
      }
      return stats;
    },
  },
  created() {
    this.fetchAll();
  },
  methods: {
    async fetchAll() {
      this.loading = true;
      try {
        const [stationsRes, pilesRes, cabinetsRes] = await Promise.all([
          getChargingStationsByPage(
            this.pagination.currentPage,
            this.pagination.pageSize,
            this.filterForm.stationType,
            this.filterForm.status
          ),
          getChargingPiles(),
          getSwapCabinets(),
        ]);
        this.stations = stationsRes?.data?.list || [];
        this.pagination.total = stationsRes?.data?.total || 0;
        this.piles = pilesRes?.data || [];
        this.cabinets = cabinetsRes?.data || [];
      } catch (e) {
        // 错误提示已在请求拦截里统一处理
      } finally {
        this.loading = false;
      }
    },
    refresh() {
      this.fetchAll();
    },
    statusTagType(status) {
      if (status === "operational") return "success";
      if (status === "suspended") return "warning";
      return "info";
    },
    renderStatus(status) {
      if (status === "operational") return "正常运营";
      if (status === "suspended") return "暂停运营";
      return status || "-";
    },
    renderStationType(stationType) {
      const typeMap = {
        integrated: "综合",
        charging_only: "仅充电",
        swap_only: "仅换电",
      };
      return typeMap[stationType] || stationType || "-";
    },
    stationTypeTagType(stationType) {
      if (stationType === "integrated") return "primary";
      if (stationType === "charging_only") return "success";
      if (stationType === "swap_only") return "warning";
      return "info";
    },
    openDetail(station) {
      this.selectedStation = station;
      this.detailVisible = true;
    },
    // 充电桩管理
    openPileManager() {
      this.pileDialogVisible = true;
      this.selectedPileIds = [];
    },
    onPileSelectionChange(rows) {
      this.selectedPileIds = rows.map((r) => r.deviceId);
    },
    async togglePileStatus(row) {
      const next = row.status === "suspended" ? "available" : "suspended";
      try {
        await updateChargingPileStatus(row.deviceId, next);
        row.status = next;
        row.lastUpdated = new Date().toISOString();
        this.$message.success("状态已更新");
      } catch (e) {}
    },
    openAddPileForm() {
      this.addPileDialogVisible = true;
      this.addPileForm = {
        deviceName: "",
        pileType: "fast_charging",
        powerLevel: 0,
        status: "available",
        currentChargingKw: 0,
      };
    },
    async submitAddPile() {
      if (!this.selectedStation) return;
      const now = new Date().toISOString();
      const payload = {
        stationId: this.selectedStation.stationId,
        deviceName: this.addPileForm.deviceName,
        pileType: this.addPileForm.pileType,
        powerLevel: this.addPileForm.powerLevel,
        status: this.addPileForm.status,
        cumulativeUsageHours: 0,
        currentChargingKw: this.addPileForm.currentChargingKw,
        createdTime: now,
        lastUpdated: now,
      };
      this.addingPile = true;
      try {
        await addChargingPile(payload);
        this.$message.success("新增成功");
        this.addPileDialogVisible = false;
        await this.refreshAfterMutation();
      } catch (e) {
      } finally {
        this.addingPile = false;
      }
    },
    async batchDeletePiles() {
      if (this.selectedPileIds.length === 0) return;
      try {
        await Promise.all(this.selectedPileIds.map((id) => deleteChargingPile(id)));
        this.$message.success("删除成功");
        this.selectedPileIds = [];
        await this.refreshAfterMutation();
      } catch (e) {}
    },
    // 换电柜管理
    openCabinetManager() {
      this.cabinetDialogVisible = true;
      this.selectedCabinetIds = [];
    },
    onCabinetSelectionChange(rows) {
      this.selectedCabinetIds = rows.map((r) => r.deviceId);
    },
    async toggleCabinetStatus(row) {
      const next = row.status === "suspended" ? "available" : "suspended";
      try {
        await updateSwapCabinetStatus(row.deviceId, next);
        row.status = next;
        row.lastUpdated = new Date().toISOString();
        this.$message.success("状态已更新");
      } catch (e) {}
    },
    openAddCabinetForm() {
      this.addCabinetDialogVisible = true;
      this.addCabinetForm = {
        deviceName: "",
        totalSlots: 0,
        availableSlots: 0,
        status: "available",
        lastRestockTime: null,
      };
    },
    async submitAddStation() {
      const now = new Date().toISOString();
      const form = this.addStationForm;
      // 将时间段数组格式化为 "HH:mm-HH:mm" 格式
      let operationHoursStr = "";
      if (form.operationHours && Array.isArray(form.operationHours) && form.operationHours.length === 2) {
        operationHoursStr = `${form.operationHours[0]}-${form.operationHours[1]}`;
      }
      const payload = {
        stationName: form.stationName,
        locationAddress: form.locationAddress,
        stationType: form.stationType,
        status: form.status,
        operationHours: operationHoursStr,
        contactPhone: form.contactPhone,
        createdTime: now,
        lastUpdated: now,
      };
      this.addingStation = true;
      try {
        await addStation(payload);
        this.$message.success("新增站点成功");
        this.addStationDialogVisible = false;
        // 刷新数据与UI
        await this.fetchAll();
        this.deleteStationDialogVisible = false;
        this.selectedStationIdsForDelete = [];
      } catch (e) {
      } finally {
        this.addingStation = false;
      }
    },
    openDeleteStationDialog() {
      this.deleteStationDialogVisible = true;
      this.selectedStationIdsForDelete = [];
    },
    onDeleteSelectionChange(rows) {
      this.selectedStationIdsForDelete = rows.map((r) => r.stationId);
    },
    async batchDeleteStations() {
      if (this.selectedStationIdsForDelete.length === 0) return;
      // 预检查：是否有关联的充电桩/换电柜
      this.deletingStations = true;
      try {
        const [pilesRes, cabinetsRes] = await Promise.all([
          getChargingPiles(),
          getSwapCabinets(),
        ]);
        const piles = pilesRes?.data || [];
        const cabinets = cabinetsRes?.data || [];
        const stationIdToPileCount = {};
        const stationIdToCabinetCount = {};
        for (const p of piles) {
          const sid = p.stationId;
          stationIdToPileCount[sid] = (stationIdToPileCount[sid] || 0) + 1;
        }
        for (const c of cabinets) {
          const sid = c.stationId;
          stationIdToCabinetCount[sid] = (stationIdToCabinetCount[sid] || 0) + 1;
        }
        const blocked = [];
        const allowed = [];
        for (const id of this.selectedStationIdsForDelete) {
          const pc = stationIdToPileCount[id] || 0;
          const cc = stationIdToCabinetCount[id] || 0;
          if (pc > 0 || cc > 0) {
            blocked.push({ id, piles: pc, cabinets: cc });
          } else {
            allowed.push(id);
          }
        }
        if (blocked.length > 0) {
          const lines = blocked.map(
            (b) => `站点ID ${b.id}：关联充电桩 ${b.piles} 个、换电柜 ${b.cabinets} 个`
          );
          await ElMessageBox.alert(
            `以下站点仍有关联设备，无法删除：\n${lines.join("\n")}`,
            "无法删除",
            { type: "warning" }
          );
        }
        if (allowed.length === 0) {
          return;
        }
        // 二次确认仅对可删除集合
        try {
          await ElMessageBox.confirm(
            `将删除 ${allowed.length} 个站点（无关联设备）。是否继续？`,
            "删除确认",
            { type: "warning" }
          );
        } catch {
          return;
        }
        // 顺序删除，收集成功/失败
        const successes = [];
        const failures = [];
        for (const id of allowed) {
          try {
            await deleteStation(id);
            successes.push(id);
          } catch (err) {
            const msg =
              (err && err.message) ||
              (err && err.response && err.response.data && err.response.data.msg) ||
              "删除失败";
            failures.push({ id, msg });
          }
        }
        // 结果反馈
        if (failures.length === 0) {
          this.$message.success(`删除成功：${successes.length} 个站点`);
        } else {
          const failLines = failures
            .map((f) => `站点ID ${f.id}：${f.msg}`)
            .join("\n");
          await ElMessageBox.alert(
            `部分删除失败。\n成功：${successes.length} 个\n失败：${failures.length} 个\n\n失败详情：\n${failLines}`,
            "删除结果",
            { type: "warning" }
          );
        }
        // 刷新数据与UI
        const res = await getChargingStations();
        this.stations = res?.data || [];
        this.deleteStationDialogVisible = false;
        this.selectedStationIdsForDelete = [];
      } finally {
        this.deletingStations = false;
      }
    },
    // 筛选和分页处理方法
    handleFilter() {
      this.pagination.currentPage = 1;
      this.fetchAll();
    },
    resetFilter() {
      this.filterForm.stationType = "";
      this.filterForm.status = "";
      this.filterForm.keyword = "";
      this.pagination.currentPage = 1;
      this.fetchAll();
    },
    handleCurrentChange(page) {
      this.pagination.currentPage = page;
      this.fetchAll();
    },
    handleSizeChange(size) {
      this.pagination.pageSize = size;
      this.pagination.currentPage = 1;
      this.fetchAll();
    },
    async refreshAfterMutation() {
      // 在增删改操作后刷新数据
      const [stationsRes, pilesRes, cabinetsRes] = await Promise.all([
        getChargingStationsByPage(
          this.pagination.currentPage,
          this.pagination.pageSize,
          this.filterForm.stationType,
          this.filterForm.status
        ),
        getChargingPiles(),
        getSwapCabinets(),
      ]);
      this.stations = stationsRes?.data?.list || [];
      this.pagination.total = stationsRes?.data?.total || 0;
      this.piles = pilesRes?.data || [];
      this.cabinets = cabinetsRes?.data || [];
    },
    formatTime(time) {
      if (!time) return "-";
      return new Date(time).toLocaleString("zh-CN");
    },
    formatDate(date) {
      if (!date) return "-";
      return new Date(date).toLocaleDateString("zh-CN");
    },
    getHealthTagType(percentage) {
      if (percentage >= 80) return "success";
      if (percentage >= 60) return "warning";
      return "danger";
    },
    getBatteryStatusTagType(status) {
      const statusMap = {
        available: "success",
        in_use: "primary",
        maintenance: "warning",
        retired: "danger",
      };
      return statusMap[status] || "info";
    },
    getBatteryStatusText(status) {
      const statusMap = {
        available: "可用",
        in_use: "使用中",
        maintenance: "维护中",
        retired: "已退役",
      };
      return statusMap[status] || status;
    },
    getSlotCardClass(slot) {
      return {
        "is-available": slot.slotStatus === "available",
        "is-occupied": slot.slotStatus === "occupied",
        "is-error": slot.slotStatus === "error",
      };
    },
    getSlotStatusText(status) {
      const statusMap = {
        'available': '可用',
        'occupied': '占用',
        'error': '故障'
      };
      return statusMap[status] || status;
    },
    async openCabinetSlots(cabinet) {
      this.slotDialogTitle = `换电柜槽位 - ${cabinet.deviceName} (#${cabinet.deviceId})`;
      this.slotDialogVisible = true;
      this.slotLoading = true;
      try {
        const res = await getCabinetSlots(cabinet.deviceId);
        this.slotRows = res?.data || [];
      } catch (e) {
        this.slotRows = [];
      } finally {
        this.slotLoading = false;
      }
    },
    async openSlotDetail(slot) {
      this.slotDetailDialogTitle = `槽位详情 - #${slot.slotNumber}`;
      this.slotDetailDialogVisible = true;
      this.slotDetailLoading = true;
      this.slotDetailSlot = slot;
      this.batteryDetail = null;
      try {
        // 先获取槽位详情项，电池ID初始为"加载中..."
        this.slotDetailItems = [
          { key: "slotId", label: "槽位ID", value: slot.slotId },
          { key: "slotNumber", label: "槽位编号", value: slot.slotNumber },
          { key: "slotStatus", label: "槽位状态", value: this.getSlotStatusText(slot.slotStatus) },
          { key: "batteryId", label: "电池ID", value: "加载中..." },
        ];
        
        // 如果槽位状态是占用，则通过API获取电池ID
        if (slot.slotStatus === 'occupied') {
          try {
            const batteryIdRes = await getBatteryIdBySlotId(slot.slotId);
            const batteryId = batteryIdRes?.data;
            
            // 更新槽位详情项中的电池ID
            this.slotDetailItems = this.slotDetailItems.map(item => 
              item.key === "batteryId" ? { ...item, value: batteryId && batteryId !== -1 ? batteryId : "-" } : item
            );
            
            // 如果获取到有效的电池ID，则获取电池详情
            if (batteryId && batteryId !== -1) {
              this.batteryDetailLoading = true;
              try {
                const batteryRes = await getBatteryById(batteryId);
                this.batteryDetail = batteryRes?.data || null;
              } catch (e) {
                this.batteryDetail = null;
              } finally {
                this.batteryDetailLoading = false;
              }
            }
          } catch (e) {
            console.error("获取电池ID失败:", e);
            // 更新槽位详情项中的电池ID为获取失败
            this.slotDetailItems = this.slotDetailItems.map(item => 
              item.key === "batteryId" ? { ...item, value: "获取失败" } : item
            );
          }
        } else {
          // 如果槽位不是占用状态，直接显示"-"
          this.slotDetailItems = this.slotDetailItems.map(item => 
            item.key === "batteryId" ? { ...item, value: "-" } : item
          );
        }
      } catch (e) {
        this.slotDetailItems = [];
      } finally {
        this.slotDetailLoading = false;
      }
    },
    async toggleStationStatus() {
      if (!this.selectedStation) return;
      const next = this.selectedStation.status === "suspended" ? "operational" : "suspended";
      try {
        await updateStationStatus(this.selectedStation.stationId, next);
        this.selectedStation.status = next;
        this.selectedStation.lastUpdated = new Date().toISOString();
        this.$message.success("状态已更新");
      } catch (e) {}
    },
    openAddStationDialog() {
      this.addStationDialogVisible = true;
      this.addStationForm = {
        stationName: "",
        locationAddress: "",
        stationType: "integrated",
        status: "operational",
        operationHours: ["00:00", "23:59"],
        contactPhone: "",
      };
    },
    async submitAddCabinet() {
      if (!this.selectedStation) return;
      const now = new Date().toISOString();
      const payload = {
        deviceId: this.addCabinetForm.deviceId,
        stationId: this.selectedStation.stationId,
        deviceName: this.addCabinetForm.deviceName,
        totalSlots: this.addCabinetForm.totalSlots,
        availableSlots: this.addCabinetForm.totalSlots,
        status: this.addCabinetForm.status,
        lastRestockTime: this.addCabinetForm.lastRestockTime ? new Date(this.addCabinetForm.lastRestockTime).toISOString() : now,
        createdTime: now,
        lastUpdated: now,
      };
      this.addingCabinet = true;
      try {
        await addSwapCabinet(payload);
        this.$message.success("新增成功");
        this.addCabinetDialogVisible = false;
        await this.refreshAfterMutation();
      } catch (e) {
      } finally {
        this.addingCabinet = false;
      }
    },
    async batchDeleteCabinets() {
      if (this.selectedCabinetIds.length === 0) return;
      try {
        await Promise.all(this.selectedCabinetIds.map((id) => deleteSwapCabinet(id)));
        this.$message.success("删除成功");
        this.selectedCabinetIds = [];
        await this.refreshAfterMutation();
      } catch (e) {}
    },
    // 搜索功能
    async handleSearch() {
      if (!this.filterForm.keyword.trim()) {
        this.$message.warning("请输入搜索关键词");
        return;
      }
      
      this.loading = true;
      this.pagination.currentPage = 1;
      
      try {
        // 使用搜索API获取数据
        const searchRes = await searchChargingStations(this.filterForm.keyword);
        this.stations = searchRes?.data || [];
        this.pagination.total = this.stations.length;
        
        // 同时获取充电桩和换电柜数据
        const [pilesRes, cabinetsRes] = await Promise.all([
          getChargingPiles(),
          getSwapCabinets(),
        ]);
        this.piles = pilesRes?.data || [];
        this.cabinets = cabinetsRes?.data || [];
      } catch (e) {
        this.$message.error("搜索失败，请稍后重试");
      } finally {
        this.loading = false;
      }
    },
    // 获取充电桩列的中文标签
    getPileColumnLabel(col) {
      const labelMap = {
        deviceId: '设备ID',
        deviceName: '设备名称',
        stationId: '站点ID',
        stationName: '所属站点',
        pileType: '充电桩类型',
        powerLevel: '额定电压(V)',
        status: '状态',
        qrcode: '二维码链接',
        lastMaintenanceDate: '上次维护时间',
        cumulativeUsageHours: '累计使用时长(h)',
        currentChargingKw: '当前充电功率(kW)',
        createdTime: '创建时间',
        lastUpdated: '最后更新时间'
      };
      return labelMap[col] || col;
    },
    // 获取换电柜列的中文标签
    getCabinetColumnLabel(col) {
      const labelMap = {
        deviceId: '设备ID',
        deviceName: '设备名称',
        stationId: '站点ID',
        stationName: '所属站点',
        status: '状态',
        qrcode: '二维码链接',
        totalSlots: '总槽位数',
        availableSlots: '可用槽位数',
        lastRestockTime: '上次电池入柜时间',
        createdTime: '创建时间',
        lastUpdated: '最后更新时间'
      };
      return labelMap[col] || col;
    },
    // 格式化充电桩列的值
    formatPileColumnValue(col, value) {
      if (value === null || value === undefined) return '-';
      
      // 状态字段
      if (col === 'status') {
        const statusMap = {
          'available': '可用',
          'suspended': '暂停',
          'charging': '充电中',
          'maintenance': '维护中'
        };
        return statusMap[value] || value;
      }
      
      // 充电桩类型
      if (col === 'pileType') {
        const typeMap = {
          'fast_charging': '快充',
          'slow_charging': '慢充'
        };
        return typeMap[value] || value;
      }
      
      // 时间字段
      if (col === 'lastMaintenanceDate' || col === 'createdTime' || col === 'lastUpdated') {
        return this.formatTime(value);
      }
      
      return value;
    },
    // 显示二维码
    showQRCode(qrCodeText) {
      this.qrCodeDialogVisible = true;
      this.qrCodeUrl = "";
      
      // 使用第三方API生成二维码
      // 需要对文本进行URL编码
      const encodedText = encodeURIComponent(qrCodeText);
      this.qrCodeUrl = `https://api.2dcode.biz/v1/create-qr-code?data=${encodedText}&size=256x256`;
    },
    // 格式化换电柜列的值
    formatCabinetColumnValue(col, value) {
      if (value === null || value === undefined) return '-';
      
      // 状态字段
      if (col === 'status') {
        const statusMap = {
          'available': '可用',
          'suspended': '暂停',
          'maintenance': '维护中'
        };
        return statusMap[value] || value;
      }
      
      // 时间字段
      if (col === 'lastRestockTime' || col === 'createdTime' || col === 'lastUpdated') {
        return this.formatTime(value);
      }
      
      return value;
    },
  },
};
</script>

<style lang="scss" scoped>
.station-list-container {
  padding: 20px;

  .header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;

    .title {
      font-size: 16px;
      font-weight: 600;
    }
  }

  .filter-container {
    margin-bottom: 16px;
    padding: 12px;
    background-color: var(--el-fill-color-lighter);
    border-radius: 4px;

    .filter-form {
      .el-form-item {
        margin-bottom: 0;
      }
    }
  }

  .card-col {
    margin-bottom: 16px;
  }

  .station-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 8px;

      .station-name {
        font-size: 16px;
        font-weight: 600;
      }
      
      .card-tags {
        display: flex;
        gap: 6px;
        
        .station-type-tag {
          margin-left: 4px;
        }
      }
    }

    .card-body {
      .item {
        display: flex;
        margin: 6px 0;

        .label {
          color: var(--el-text-color-secondary);
          margin-right: 8px;
        }
        .value {
          color: var(--el-text-color-primary);
        }
      }
    }

    .card-actions {
      margin-top: 8px;
      text-align: right;
    }
  }

  .detail-footer {
    width: 100%;
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .dialog-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    width: 100%;
    .dialog-title {
      font-weight: 600;
    }
    .dialog-actions > *:not(:last-child) {
      margin-right: 8px;
    }
  }

  .slot-grid-wrapper {
    min-height: 120px;
  }
  .slot-empty {
    padding: 32px 0;
    text-align: center;
    color: var(--el-text-color-secondary);
  }
  .slot-grid {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 14px 14px;
    padding: 6px 2px;
  }
  .slot-item {
    display: flex;
    flex-direction: column;
    align-items: center;
  }
  .slot-card {
    width: 100%;
    height: 92px;
    border-radius: 14px;
    cursor: pointer;
    user-select: none;
    outline: none;
    box-shadow: 0 6px 18px rgba(0, 0, 0, 0.08);
    transition: transform 0.12s ease, box-shadow 0.12s ease, filter 0.12s ease;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
  }
  .slot-card:hover {
    transform: translateY(-1px);
    box-shadow: 0 10px 22px rgba(0, 0, 0, 0.12);
    filter: brightness(1.02);
  }
  .slot-card:focus-visible {
    box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.35), 0 10px 22px rgba(0, 0, 0, 0.12);
  }
  .slot-card.is-available {
    background: linear-gradient(135deg, #18a058, #2bd27b);
  }
  .slot-card.is-occupied {
    background: linear-gradient(135deg, #d97706, #f59e0b);
  }
  .slot-card.is-error {
    background: linear-gradient(135deg, #dc2626, #f87171);
  }
  .slot-card-inner {
    width: 100%;
    padding: 12px 12px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 10px;
  }
  .slot-card-top {
    display: flex;
    flex-direction: column;
    gap: 6px;
    min-width: 0;
  }
  .slot-title {
    font-weight: 700;
    font-size: 14px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }
  .slot-status {
    font-size: 12px;
    opacity: 0.92;
  }
  .slot-battery-icon {
    flex: 0 0 auto;
    display: flex;
    align-items: center;
    justify-content: center;
    color: rgba(255, 255, 255, 0.98);
  }
  .slot-id {
    margin-top: 8px;
    font-size: 12px;
    color: var(--el-text-color-secondary);
  }
  .slot-battery-loading,
  .slot-battery-empty {
    padding: 10px 0;
    color: var(--el-text-color-secondary);
  }
  .pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }
  
  .qrcode-link {
    color: var(--el-color-primary);
    cursor: pointer;
    text-decoration: underline;
  }
  
  .qr-code-container {
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 20px;
  }
  
  .qr-code-image {
    max-width: 100%;
    height: auto;
  }
  
  .qr-code-loading {
    padding: 50px 0;
    text-align: center;
    color: var(--el-text-color-secondary);
  }
}
</style>