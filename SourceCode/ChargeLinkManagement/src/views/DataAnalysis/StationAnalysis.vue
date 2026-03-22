<template>
    <div class="station-analysis-container">
        <el-card shadow="never">
            <template #header>
                <div class="card-header">
                    <span>站点数据分析</span>
                    <div class="header-actions">
                        <el-radio-group v-model="orderType" size="small" @change="handleOrderTypeChange">
                            <el-radio-button label="all">全部</el-radio-button>
                            <el-radio-button label="recharge">充电</el-radio-button>
                            <el-radio-button label="swap">换电</el-radio-button>
                        </el-radio-group>
                        <el-select v-model="selectedStation" placeholder="选择站点" clearable style="width: 180px; margin-left: 12px" @change="handleStationChange">
                            <el-option label="全部站点" :value="null" />
                            <el-option v-for="station in stationList" :key="station.stationId" :label="station.stationName" :value="station.stationId" />
                        </el-select>
                        <el-date-picker
                            v-model="dateRange"
                            type="daterange"
                            range-separator="至"
                            start-placeholder="开始日期"
                            end-placeholder="结束日期"
                            format="YYYY-MM-DD"
                            value-format="YYYY-MM-DD"
                            style="width: 240px; margin-left: 12px"
                            @change="handleDateChange"
                        />
                    </div>
                </div>
            </template>

            <el-tabs v-model="activeTab" @tab-click="handleTabClick">
                <el-tab-pane label="收入排行" name="revenue">
                    <div ref="revenueChartRef" class="chart-container" v-loading="loading"></div>
                </el-tab-pane>

                <el-tab-pane label="订单趋势" name="trend">
                    <div ref="trendChartRef" class="chart-container" v-loading="loading"></div>
                </el-tab-pane>

                <el-tab-pane label="高峰时段" name="peak">
                    <div ref="peakHourChartRef" class="chart-container" v-loading="loading"></div>
                </el-tab-pane>

                <el-tab-pane label="站点利用率" name="utilization">
                    <div ref="utilizationChartRef" class="chart-container" v-loading="loading"></div>
                </el-tab-pane>
            </el-tabs>
        </el-card>
    </div>
</template>

<script>
import * as echarts from 'echarts';
import { getStationRevenueTop, getOrderTrend, getStationUtilization, getPeakHourAnalysis } from '@/api/statistics';
import { getChargingStations } from '@/api/stations';

export default {
    name: 'StationAnalysis',
    data() {
        return {
            activeTab: 'revenue',
            loading: false,
            orderType: 'all',
            selectedStation: null,
            dateRange: [],
            stationList: [],
            revenueChart: null,
            trendChart: null,
            peakHourChart: null,
            utilizationChart: null
        };
    },
    mounted() {
        this.initDateRange();
        this.loadStationList();
        this.$nextTick(() => {
            this.initCurrentChart();
        });
        window.addEventListener('resize', this.handleResize);
    },
    beforeUnmount() {
        window.removeEventListener('resize', this.handleResize);
        this.disposeCharts();
    },
    methods: {
        initDateRange() {
            const end = new Date();
            const start = new Date();
            start.setDate(start.getDate() - 30);
            this.dateRange = [
                start.toISOString().split('T')[0],
                end.toISOString().split('T')[0]
            ];
        },

        async loadStationList() {
            try {
                const res = await getChargingStations();
                this.stationList = res.data || res || [];
            } catch (error) {
                console.error('加载站点列表失败:', error);
            }
        },

        handleTabClick() {
            this.$nextTick(() => {
                this.initCurrentChart();
            });
        },

        handleOrderTypeChange() {
            this.initCurrentChart();
        },

        initCurrentChart() {
            switch (this.activeTab) {
                case 'revenue':
                    this.initRevenueChart();
                    break;
                case 'trend':
                    this.initTrendChart();
                    break;
                case 'peak':
                    this.initPeakHourChart();
                    break;
                case 'utilization':
                    this.initUtilizationChart();
                    break;
            }
        },

        disposeCharts() {
            this.revenueChart?.dispose();
            this.trendChart?.dispose();
            this.peakHourChart?.dispose();
            this.utilizationChart?.dispose();
        },

        handleResize() {
            this.revenueChart?.resize();
            this.trendChart?.resize();
            this.peakHourChart?.resize();
            this.utilizationChart?.resize();
        },

        handleStationChange() {
            if (this.activeTab === 'trend' || this.activeTab === 'peak') {
                this.initCurrentChart();
            }
        },

        handleDateChange() {
            if (this.activeTab === 'trend') {
                this.initTrendChart();
            }
        },

        getOrderTypeLabel() {
            const labels = { all: '全部', recharge: '充电', swap: '换电' };
            return labels[this.orderType] || '全部';
        },

        async initRevenueChart() {
            if (!this.$refs.revenueChartRef) return;
            
            this.loading = true;
            try {
                const res = await getStationRevenueTop(10, this.orderType);
                const data = res.data || res || [];
                
                if (!this.revenueChart) {
                    this.revenueChart = echarts.init(this.$refs.revenueChartRef);
                }

                const names = data.map(item => item.stationName || `站点${item.stationId}`);
                const values = data.map(item => parseFloat(item.totalRevenue) || 0);

                this.revenueChart.setOption({
                    title: { text: `站点收入 TOP10 (${this.getOrderTypeLabel()})`, left: 'center' },
                    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
                    grid: { left: '3%', right: '10%', bottom: '3%', containLabel: true },
                    xAxis: { type: 'value', name: '收入 (元)' },
                    yAxis: { type: 'category', data: names.reverse() },
                    series: [{
                        name: '收入',
                        type: 'bar',
                        data: values.reverse(),
                        itemStyle: { color: '#409EFF' },
                        label: { show: true, position: 'right', formatter: '{c} 元' }
                    }]
                });
            } catch (error) {
                console.error('加载收入排行失败:', error);
                this.$message.error('加载收入排行失败');
            } finally {
                this.loading = false;
            }
        },

        async initTrendChart() {
            if (!this.$refs.trendChartRef) return;
            
            this.loading = true;
            try {
                const params = { orderType: this.orderType };
                if (this.selectedStation) params.stationId = this.selectedStation;
                if (this.dateRange && this.dateRange.length === 2) {
                    params.startDate = this.dateRange[0];
                    params.endDate = this.dateRange[1];
                }
                
                const res = await getOrderTrend(params);
                const data = res.data || res || [];
                
                if (!this.trendChart) {
                    this.trendChart = echarts.init(this.$refs.trendChartRef);
                }

                const dates = data.map(item => item.date);
                const orderCounts = data.map(item => item.orderCount || 0);
                const revenues = data.map(item => parseFloat(item.totalRevenue) || 0);

                this.trendChart.setOption({
                    title: { text: `订单量趋势 (${this.getOrderTypeLabel()})`, left: 'center' },
                    tooltip: { trigger: 'axis' },
                    legend: { data: ['订单量', '收入'], bottom: 0 },
                    grid: { left: '3%', right: '4%', bottom: '10%', top: '15%', containLabel: true },
                    xAxis: { type: 'category', boundaryGap: false, data: dates },
                    yAxis: [
                        { type: 'value', name: '订单量', position: 'left' },
                        { type: 'value', name: '收入 (元)', position: 'right' }
                    ],
                    series: [
                        { name: '订单量', type: 'line', data: orderCounts, smooth: true, itemStyle: { color: '#409EFF' } },
                        { name: '收入', type: 'line', yAxisIndex: 1, data: revenues, smooth: true, itemStyle: { color: '#67C23A' } }
                    ]
                });
            } catch (error) {
                console.error('加载订单趋势失败:', error);
                this.$message.error('加载订单趋势失败');
            } finally {
                this.loading = false;
            }
        },

        async initPeakHourChart() {
            if (!this.$refs.peakHourChartRef) return;
            
            this.loading = true;
            try {
                const res = await getPeakHourAnalysis(this.selectedStation, this.orderType);
                const data = res.data || res || [];
                
                if (!this.peakHourChart) {
                    this.peakHourChart = echarts.init(this.$refs.peakHourChartRef);
                }

                const hours = data.map(item => `${item.hour}:00`);
                const counts = data.map(item => item.orderCount || 0);

                this.peakHourChart.setOption({
                    title: { text: `各时段订单分布 (${this.getOrderTypeLabel()})`, left: 'center' },
                    tooltip: { trigger: 'axis' },
                    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
                    xAxis: { type: 'category', data: hours, name: '时间' },
                    yAxis: { type: 'value', name: '订单量' },
                    series: [{
                        name: '订单量',
                        type: 'bar',
                        data: counts,
                        itemStyle: { color: '#E6A23C' }
                    }]
                });
            } catch (error) {
                console.error('加载高峰时段失败:', error);
                this.$message.error('加载高峰时段失败');
            } finally {
                this.loading = false;
            }
        },

        async initUtilizationChart() {
            if (!this.$refs.utilizationChartRef) return;
            
            this.loading = true;
            try {
                const res = await getStationUtilization(this.orderType);
                const data = res.data || res || [];
                
                if (!this.utilizationChart) {
                    this.utilizationChart = echarts.init(this.$refs.utilizationChartRef);
                }

                const chartData = data
                    .map(item => ({ name: item.stationName || `站点${item.stationId}`, value: item.orderCount || 0 }))
                    .sort((a, b) => b.value - a.value)
                    .slice(0, 10);

                this.utilizationChart.setOption({
                    title: { text: `站点订单量分布 (${this.getOrderTypeLabel()})`, left: 'center' },
                    tooltip: { trigger: 'item', formatter: '{b}: {c} 单 ({d}%)' },
                    legend: { type: 'scroll', orient: 'vertical', right: 10, top: 20, bottom: 20 },
                    series: [{
                        name: '订单量',
                        type: 'pie',
                        radius: ['40%', '70%'],
                        center: ['40%', '50%'],
                        data: chartData,
                        label: { show: false }
                    }]
                });
            } catch (error) {
                console.error('加载利用率数据失败:', error);
                this.$message.error('加载利用率数据失败');
            } finally {
                this.loading = false;
            }
        }
    }
};
</script>

<style scoped>
.station-analysis-container {
    padding: 20px;
}

.card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.header-actions {
    display: flex;
    align-items: center;
}

.chart-container {
    height: 500px;
    width: 100%;
}
</style>
