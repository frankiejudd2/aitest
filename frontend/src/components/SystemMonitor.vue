<script setup lang="ts">
import { ref, onMounted, onUnmounted, onUpdated, nextTick } from 'vue';
import * as echarts from 'echarts';
import axios from 'axios';

interface SystemInfo {
  cpu: {
    usage: number;
    cores: number;
    frequency: number;
  };
  memory: {
    total: number;
    used: number;
    free: number;
  };
  disk: {
    total: number;
    used: number;
    free: number;
  };
  processes: {
    name: string;
    cpu: number;
    memory: number;
    pid: number;
  }[];
}

const systemInfo = ref<SystemInfo | null>(null);
const loading = ref(true);
const error = ref('');

const cpuChartRef = ref<HTMLElement | null>(null);
const memoryChartRef = ref<HTMLElement | null>(null);
const diskChartRef = ref<HTMLElement | null>(null);
const processesChartRef = ref<HTMLElement | null>(null);
const cpuHistoryChartRef = ref<HTMLElement | null>(null);

let cpuChart: echarts.ECharts | null = null;
let memoryChart: echarts.ECharts | null = null;
let diskChart: echarts.ECharts | null = null;
let processesChart: echarts.ECharts | null = null;
let cpuHistoryChart: echarts.ECharts | null = null;

const cpuHistory = ref<number[]>([]);
const memoryHistory = ref<number[]>([]);
const diskHistory = ref<number[]>([]);

const fetchSystemInfo2 = async () => {
    // Fetch initial data
  await fetchSystemInfo();
  
  // Wait for DOM to be fully rendered
  await nextTick();
  if (initCharts()) {
    chartsInitialized.value = true;
  }
};

const fetchSystemInfo = async () => {
  try {
    loading.value = true;
    error.value = '';
    const response = await axios.get('http://localhost:8080/api/system/info');
    systemInfo.value = response.data;
    updateHistory();
  } catch (err) {
    console.error('Error fetching system info:', err);
    error.value = '获取系统信息失败';
  } finally {
    loading.value = false;
  }
};

const initCharts = (): boolean => {
  console.log('Initializing charts...');
  
  // Check if all chart DOM elements are available
  if (!cpuChartRef.value || !memoryChartRef.value || !diskChartRef.value || !processesChartRef.value || !cpuHistoryChartRef.value) {
    console.log('Chart DOM elements not ready, skipping initialization');
    return false;
  }
  
  // CPU Chart
  console.log('CPU Chart Ref:', cpuChartRef.value);
  if (cpuChartRef.value) {
    // Dispose existing chart if it exists
    if (cpuChart) {
      cpuChart.dispose();
    }
    cpuChart = echarts.init(cpuChartRef.value);
    console.log('CPU chart initialized:', cpuChart);
  }

  // Memory Chart
  console.log('Memory Chart Ref:', memoryChartRef.value);
  if (memoryChartRef.value) {
    // Dispose existing chart if it exists
    if (memoryChart) {
      memoryChart.dispose();
    }
    memoryChart = echarts.init(memoryChartRef.value);
    console.log('Memory chart initialized:', memoryChart);
  }

  // Disk Chart
  console.log('Disk Chart Ref:', diskChartRef.value);
  if (diskChartRef.value) {
    // Dispose existing chart if it exists
    if (diskChart) {
      diskChart.dispose();
    }
    diskChart = echarts.init(diskChartRef.value);
    console.log('Disk chart initialized:', diskChart);
  }

  // Processes Chart
  console.log('Processes Chart Ref:', processesChartRef.value);
  if (processesChartRef.value) {
    // Dispose existing chart if it exists
    if (processesChart) {
      processesChart.dispose();
    }
    processesChart = echarts.init(processesChartRef.value);
    console.log('Processes chart initialized:', processesChart);
  }

  // CPU History Chart
  console.log('CPU History Chart Ref:', cpuHistoryChartRef.value);
  if (cpuHistoryChartRef.value) {
    // Dispose existing chart if it exists
    if (cpuHistoryChart) {
      cpuHistoryChart.dispose();
    }
    cpuHistoryChart = echarts.init(cpuHistoryChartRef.value);
    console.log('CPU History chart initialized:', cpuHistoryChart);
  }

  // Update charts if system info is already available
  console.log('System info available:', !!systemInfo.value);
  console.log('All charts initialized:', !!cpuChart && !!memoryChart && !!diskChart && !!processesChart && !!cpuHistoryChart);
  if (systemInfo.value && cpuChart && memoryChart && diskChart && processesChart && cpuHistoryChart) {
    console.log('Updating charts...');
    updateCharts();
    return true;
  }
  
  return false;
};

const updateHistory = () => {
  if (!systemInfo.value) return;

  // Update CPU history
  cpuHistory.value.push(systemInfo.value.cpu.usage);
  if (cpuHistory.value.length > 30) {
    cpuHistory.value.shift();
  }

  // Update memory history
  const memoryUsage = (systemInfo.value.memory.used / systemInfo.value.memory.total) * 100;
  memoryHistory.value.push(memoryUsage);
  if (memoryHistory.value.length > 30) {
    memoryHistory.value.shift();
  }

  // Update disk history
  const diskUsage = (systemInfo.value.disk.used / systemInfo.value.disk.total) * 100;
  diskHistory.value.push(diskUsage);
  if (diskHistory.value.length > 30) {
    diskHistory.value.shift();
  }
};

const updateCharts = () => {
  if (!systemInfo.value) return;

  // Update CPU Chart
  if (cpuChart) {
    const cpuOption = {
      title: {
        text: 'CPU 使用率',
        left: 'center',
        textStyle: {
          color: '#e0e0e0',
          fontSize: 16,
          fontWeight: 'normal'
        }
      },
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c}%',
        backgroundColor: 'rgba(20, 20, 40, 0.9)',
        borderColor: '#3a86ff',
        textStyle: {
          color: '#ffffff'
        }
      },
      series: [
        {
          name: 'CPU 使用率',
          type: 'gauge',
          startAngle: 180,
          endAngle: 0,
          min: 0,
          max: 100,
          splitNumber: 10,
          axisLine: {
            lineStyle: {
              width: 25,
              color: [
                [0.3, '#00ff88'],
                [0.7, '#ffaa00'],
                [1, '#ff3d71']
              ]
            }
          },
          pointer: {
            icon: 'path://M12.8,0.7l12,40.1H0.7L12.8,0.7z',
            length: '12%',
            width: 16,
            offsetCenter: [0, '-60%'],
            itemStyle: {
              color: 'auto'
            }
          },
          axisTick: {
            length: 10,
            lineStyle: {
              color: 'auto',
              width: 2
            }
          },
          splitLine: {
            length: 18,
            lineStyle: {
              color: 'auto',
              width: 4
            }
          },
          axisLabel: {
            color: '#e0e0e0',
            fontSize: 14,
            distance: -50,
            formatter: function (value: number) {
              if (value === 0 || value === 100) {
                return value;
              } else {
                return '';
              }
            }
          },
          detail: {
            fontSize: 36,
            offsetCenter: [0, '-10%'],
            valueAnimation: true,
            formatter: function (value: number) {
              return Math.round(value) + '%';
            },
            color: 'auto',
            fontWeight: 'bold'
          },
          data: [
            {
              value: systemInfo.value.cpu.usage,
              name: 'CPU 使用率'
            }
          ]
        }
      ]
    };
    cpuChart.setOption(cpuOption);
  }

  // Update Memory Chart
  if (memoryChart) {
    const memoryOption = {
      title: {
        text: '内存使用率',
        left: 'center',
        textStyle: {
          color: '#e0e0e0',
          fontSize: 16,
          fontWeight: 'normal'
        }
      },
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c} GB ({d}%)',
        backgroundColor: 'rgba(20, 20, 40, 0.9)',
        borderColor: '#3a86ff',
        textStyle: {
          color: '#ffffff'
        }
      },
      legend: {
        orient: 'vertical',
        left: 'left',
        textStyle: {
          color: '#e0e0e0'
        }
      },
      series: [
        {
          name: '内存',
          type: 'pie',
          radius: ['40%', '70%'],
          center: ['50%', '60%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: '#1e1e2f',
            borderWidth: 2
          },
          label: {
            show: false,
            position: 'center'
          },
          emphasis: {
            label: {
              show: true,
              fontSize: '18',
              fontWeight: 'bold',
              color: '#ffffff'
            },
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          },
          labelLine: {
            show: false
          },
          data: [
            {
              value: (systemInfo.value.memory.used / (1024 * 1024 * 1024)).toFixed(2),
              name: '已使用',
              itemStyle: {
                color: '#3a86ff'
              }
            },
            {
              value: (systemInfo.value.memory.free / (1024 * 1024 * 1024)).toFixed(2),
              name: '空闲',
              itemStyle: {
                color: '#8338ec'
              }
            }
          ]
        }
      ]
    };
    memoryChart.setOption(memoryOption);
  }

  // Update Disk Chart
  if (diskChart) {
    const diskOption = {
      title: {
        text: '磁盘使用情况',
        left: 'center',
        textStyle: {
          color: '#e0e0e0',
          fontSize: 16,
          fontWeight: 'normal'
        }
      },
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        },
        backgroundColor: 'rgba(20, 20, 40, 0.9)',
        borderColor: '#3a86ff',
        textStyle: {
          color: '#ffffff'
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: ['已使用', '空闲'],
        axisLine: {
          lineStyle: {
            color: '#444466'
          }
        },
        axisLabel: {
          color: '#e0e0e0'
        }
      },
      yAxis: {
        type: 'value',
        name: 'GB',
        axisLine: {
          lineStyle: {
            color: '#444466'
          }
        },
        axisLabel: {
          color: '#e0e0e0',
          formatter: '{value}'
        },
        splitLine: {
          lineStyle: {
            color: 'rgba(255, 255, 255, 0.1)'
          }
        }
      },
      series: [
        {
          name: '磁盘',
          type: 'bar',
          barWidth: '60%',
          data: [
            (systemInfo.value.disk.used / (1024 * 1024 * 1024)).toFixed(2),
            (systemInfo.value.disk.free / (1024 * 1024 * 1024)).toFixed(2)
          ],
          itemStyle: {
            borderRadius: [8, 8, 0, 0],
            color: function(params: any) {
              const colors = ['#ff006e', '#8338ec'];
              return colors[params.dataIndex];
            }
          },
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          }
        }
      ]
    };
    diskChart.setOption(diskOption);
  }

  // Update Processes Chart
  if (processesChart && systemInfo.value.processes.length > 0) {
    const topProcesses = systemInfo.value.processes
      .sort((a, b) => b.cpu - a.cpu)
      .slice(0, 8);

    const processesOption = {
      title: {
        text: 'CPU占用最高的进程',
        left: 'center',
        textStyle: {
          color: '#e0e0e0',
          fontSize: 16,
          fontWeight: 'normal'
        }
      },
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        },
        backgroundColor: 'rgba(20, 20, 40, 0.9)',
        borderColor: '#3a86ff',
        textStyle: {
          color: '#ffffff'
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'value',
        axisLine: {
          lineStyle: {
            color: '#444466'
          }
        },
        axisLabel: {
          color: '#e0e0e0'
        },
        splitLine: {
          lineStyle: {
            color: 'rgba(255, 255, 255, 0.1)'
          }
        }
      },
      yAxis: {
        type: 'category',
        data: topProcesses.map(p => p.name),
        axisLine: {
          lineStyle: {
            color: '#444466'
          }
        },
        axisLabel: {
          color: '#e0e0e0',
          interval: 0,
          rotate: 30,
          fontSize: 12
        }
      },
      series: [
        {
          name: 'CPU使用率 (%)',
          type: 'bar',
          barWidth: '60%',
          data: topProcesses.map(p => p.cpu),
          itemStyle: {
            borderRadius: [0, 4, 4, 0],
            color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
              { offset: 0, color: '#3a86ff' },
              { offset: 1, color: '#8338ec' }
            ])
          },
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          }
        }
      ]
    };
    processesChart.setOption(processesOption);
  }

  // Update CPU History Chart
  if (cpuHistoryChart && cpuHistory.value.length > 0) {
    const cpuHistoryOption = {
      title: {
        text: 'CPU使用率历史 (最近2.5分钟)',
        left: 'center',
        textStyle: {
          color: '#e0e0e0',
          fontSize: 16,
          fontWeight: 'normal'
        }
      },
      tooltip: {
        trigger: 'axis',
        backgroundColor: 'rgba(20, 20, 40, 0.9)',
        borderColor: '#3a86ff',
        textStyle: {
          color: '#ffffff'
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: Array.from({ length: cpuHistory.value.length }, (_, i) => i),
        axisLine: {
          lineStyle: {
            color: '#444466'
          }
        },
        axisLabel: {
          color: '#e0e0e0',
          formatter: ''
        }
      },
      yAxis: {
        type: 'value',
        name: 'CPU 使用率',
        min: 0,
        max: 100,
        axisLine: {
          lineStyle: {
            color: '#444466'
          }
        },
        axisLabel: {
          color: '#e0e0e0'
        },
        splitLine: {
          lineStyle: {
            color: 'rgba(255, 255, 255, 0.1)'
          }
        }
      },
      series: [
        {
          name: 'CPU Usage',
          type: 'line',
          stack: 'Total',
          data: cpuHistory.value,
          smooth: true,
          lineStyle: {
            color: '#3a86ff',
            width: 2
          },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(58, 134, 255, 0.5)' },
              { offset: 1, color: 'rgba(58, 134, 255, 0.1)' }
            ])
          },
          itemStyle: {
            color: '#3a86ff'
          }
        }
      ]
    };
    cpuHistoryChart.setOption(cpuHistoryOption);
  }
};

const handleResize = () => {
  cpuChart?.resize();
  memoryChart?.resize();
  diskChart?.resize();
  processesChart?.resize();
  cpuHistoryChart?.resize();
};

// Track if charts have been initialized
const chartsInitialized = ref(false);

// Initialize charts only once when component is mounted
onMounted(async () => {
  // Fetch initial data
  await fetchSystemInfo();
  // Wait for DOM to be fully rendered
  await nextTick();
  // Initialize charts with a small delay to ensure DOM is ready
  if (initCharts()) {
    chartsInitialized.value = true;
  }
  
  // Handle window resize
  window.addEventListener('resize', handleResize);
  
  // Set up periodic data refresh (without re-initializing charts)
  const interval = setInterval(async () => {
    await fetchSystemInfo2();
  }, 60000);
  
  // Cleanup on component unmount
  onUnmounted(() => {
    clearInterval(interval);
    window.removeEventListener('resize', handleResize);
    cpuChart?.dispose();
    memoryChart?.dispose();
    diskChart?.dispose();
    processesChart?.dispose();
    cpuHistoryChart?.dispose();
  });
});
</script>

<template>
  <div class="system-monitor">
    <div class="dashboard-header">
      <h1 class="dashboard-title">
        <span class="title-icon">📊</span>
        系统监控面板
      </h1>
      <div class="dashboard-controls">
        <button @click="fetchSystemInfo2" class="refresh-button">
          <span class="refresh-icon">🔄</span>
          刷新
        </button>
      </div>
    </div>
    
    <div v-if="loading" class="loading-container">
      <div class="loading-spinner"></div>
      <p class="loading-text">正在加载系统信息...</p>
    </div>
    
    <div v-else-if="error" class="error-container">
      <div class="error-icon">⚠️</div>
      <p class="error-text">{{ error }}</p>
      <button @click="fetchSystemInfo2" class="retry-button">重试</button>
    </div>
    
    <div v-else-if="systemInfo" class="dashboard-grid">
      <!-- CPU Card -->
      <div class="dashboard-card cpu-card">
        <div class="card-header">
          <div class="card-title">
            <span class="card-icon">💻</span>
            CPU 信息
          </div>
          <div class="card-details">
            <span class="detail-item">{{ systemInfo.cpu.cores }} 核心</span>
            <span class="detail-item">{{ systemInfo.cpu.frequency }} MHz</span>
          </div>
        </div>
        <div ref="cpuChartRef" class="chart-container"></div>
      </div>
      
      <!-- Memory Card -->
      <div class="dashboard-card memory-card">
        <div class="card-header">
          <div class="card-title">
            <span class="card-icon">🧠</span>
            内存信息
          </div>
          <div class="card-details">
            <span class="detail-item">总计: {{ (systemInfo.memory.total / (1024 * 1024 * 1024)).toFixed(2) }} GB</span>
          </div>
        </div>
        <div ref="memoryChartRef" class="chart-container"></div>
      </div>
      
      <!-- Disk Card -->
      <div class="dashboard-card disk-card">
        <div class="card-header">
          <div class="card-title">
            <span class="card-icon">💾</span>
            磁盘信息
          </div>
          <div class="card-details">
            <span class="detail-item">总计: {{ (systemInfo.disk.total / (1024 * 1024 * 1024)).toFixed(2) }} GB</span>
          </div>
        </div>
        <div ref="diskChartRef" class="chart-container"></div>
      </div>
      
      <!-- CPU History Card -->
      <div class="dashboard-card cpu-history-card">
        <div class="card-header">
          <div class="card-title">
            <span class="card-icon">📈</span>
            CPU 使用历史
          </div>
        </div>
        <div ref="cpuHistoryChartRef" class="chart-container"></div>
      </div>
      
      <!-- Processes Card -->
      <div class="dashboard-card processes-card">
        <div class="card-header">
          <div class="card-title">
            <span class="card-icon">📋</span>
            运行中的进程
          </div>
          <div class="card-details">
            <span class="detail-item">{{ systemInfo.processes.length }} 个进程</span>
          </div>
        </div>
        <div ref="processesChartRef" class="chart-container"></div>
      </div>
    </div>
    
    <!-- Status Bar -->
    <div class="status-bar">
      <div class="status-item">
        <span class="status-label">上次更新:</span>
        <span class="status-value">{{ new Date().toLocaleTimeString() }}</span>
      </div>
      <div class="status-item">
        <span class="status-label">刷新频率:</span>
        <span class="status-value">5 秒</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.system-monitor {
  min-height: 100vh;
  background: linear-gradient(135deg, #050508 0%, #0a0a14 50%, #0d1117 100%);
  color: #ffffff;
  padding: 24px;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  position: relative;
  overflow: hidden;
}

.system-monitor::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(ellipse at 15% 15%, rgba(139, 92, 246, 0.18) 0%, transparent 55%),
    radial-gradient(ellipse at 85% 85%, rgba(59, 130, 246, 0.15) 0%, transparent 55%),
    radial-gradient(ellipse at 50% 50%, rgba(236, 72, 153, 0.08) 0%, transparent 70%);
  pointer-events: none;
  z-index: 0;
  animation: pulseBackground 8s ease-in-out infinite;
}

@keyframes pulseBackground {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.8;
  }
}

.system-monitor::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: 
    linear-gradient(rgba(255,255,255,0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255,255,255,0.03) 1px, transparent 1px);
  background-size: 50px 50px;
  pointer-events: none;
  z-index: 0;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
  padding: 24px 32px;
  background: linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0.03) 100%);
  border-radius: 24px;
  backdrop-filter: blur(24px);
  border: 1px solid rgba(255, 255, 255, 0.12);
  box-shadow: 
    0 8px 40px rgba(0, 0, 0, 0.4),
    inset 0 1px 0 rgba(255, 255, 255, 0.15),
    0 0 0 1px rgba(255,255,255,0.05);
  position: relative;
  z-index: 1;
  overflow: hidden;
}

.dashboard-header::before {
  content: '';
  position: absolute;
  top: 0;
  left: -50%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.08), transparent);
  animation: shimmer 6s infinite;
  pointer-events: none;
}

@keyframes shimmer {
  0% {
    transform: translateX(-100%);
  }
  100% {
    transform: translateX(200%);
  }
}

.dashboard-title {
  font-size: 1.75rem;
  font-weight: 600;
  color: #ffffff;
  display: flex;
  align-items: center;
  gap: 16px;
  margin: 0;
  letter-spacing: -0.02em;
}

.title-icon {
  font-size: 1.75rem;
  filter: drop-shadow(0 2px 8px rgba(255,255,255,0.3));
}

.dashboard-controls {
  display: flex;
  gap: 12px;
}

.refresh-button {
  padding: 14px 32px;
  background: linear-gradient(135deg, #3b82f6 0%, #8b5cf6 50%, #ec4899 100%);
  background-size: 200% 200%;
  color: white;
  border: none;
  border-radius: 14px;
  cursor: pointer;
  font-size: 0.95rem;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 10px;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 
    0 4px 16px rgba(59, 130, 246, 0.4),
    0 0 0 1px rgba(59, 130, 246, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.2);
  position: relative;
  overflow: hidden;
}

.refresh-button::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.2), transparent);
  transition: left 0.5s;
}

.refresh-button:hover {
  transform: translateY(-4px) scale(1.02);
  box-shadow: 
    0 12px 32px rgba(59, 130, 246, 0.5),
    0 0 0 4px rgba(59, 130, 246, 0.2),
    inset 0 1px 0 rgba(255, 255, 255, 0.3);
  background-position: 100% 0;
}

.refresh-button:hover::before {
  left: 100%;
}

.refresh-button:active {
  transform: translateY(-2px) scale(0.99);
}

.refresh-icon {
  font-size: 1.1rem;
  transition: transform 0.5s ease;
}

.refresh-button:hover .refresh-icon {
  transform: rotate(180deg);
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  gap: 24px;
  position: relative;
  z-index: 1;
}

.loading-spinner {
  width: 56px;
  height: 56px;
  border: 3px solid rgba(255, 255, 255, 0.08);
  border-top-color: #3b82f6;
  border-right-color: #8b5cf6;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  box-shadow: 
    0 0 30px rgba(59, 130, 246, 0.3),
    inset 0 0 20px rgba(139, 92, 246, 0.1);
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.loading-text {
  font-size: 1.1rem;
  color: rgba(255, 255, 255, 0.7);
  letter-spacing: 0.05em;
}

.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  gap: 24px;
  text-align: center;
  position: relative;
  z-index: 1;
}

.error-icon {
  font-size: 3.5rem;
  filter: drop-shadow(0 4px 12px rgba(255, 107, 107, 0.4));
}

.error-text {
  font-size: 1.1rem;
  color: #f87171;
  max-width: 500px;
  line-height: 1.6;
}

.retry-button {
  padding: 14px 32px;
  background: linear-gradient(135deg, #ef4444 0%, #f97316 50%, #eab308 100%);
  background-size: 200% 200%;
  color: white;
  border: none;
  border-radius: 14px;
  cursor: pointer;
  font-size: 0.95rem;
  font-weight: 600;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 
    0 4px 16px rgba(239, 68, 68, 0.4),
    0 0 0 1px rgba(239, 68, 68, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.2);
  position: relative;
  overflow: hidden;
}

.retry-button::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.2), transparent);
  transition: left 0.5s;
}

.retry-button:hover {
  transform: translateY(-4px) scale(1.02);
  box-shadow: 
    0 12px 32px rgba(239, 68, 68, 0.5),
    0 0 0 4px rgba(239, 68, 68, 0.2),
    inset 0 1px 0 rgba(255, 255, 255, 0.3);
  background-position: 100% 0;
}

.retry-button:hover::before {
  left: 100%;
}

.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  grid-template-rows: auto auto;
  gap: 24px;
  margin-bottom: 32px;
  position: relative;
  z-index: 1;
}

.cpu-card {
  grid-column: span 2;
  min-height: 400px;
}

.cpu-card .chart-container {
  height: 320px;
}

.dashboard-card {
  background: linear-gradient(135deg, rgba(255,255,255,0.08) 0%, rgba(255,255,255,0.03) 100%);
  border-radius: 24px;
  padding: 24px;
  backdrop-filter: blur(24px);
  border: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow: 
    0 8px 36px rgba(0, 0, 0, 0.35),
    inset 0 1px 0 rgba(255, 255, 255, 0.1),
    0 0 0 1px rgba(255,255,255,0.03);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
  min-height: 320px;
}

.dashboard-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, #3b82f6, #8b5cf6, #ec4899);
  transform: scaleX(0);
  transform-origin: left;
  transition: transform 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.dashboard-card::after {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255,255,255,0.04) 0%, transparent 70%);
  opacity: 0;
  transition: opacity 0.4s ease;
  pointer-events: none;
}

.dashboard-card:hover {
  transform: translateY(-8px) scale(1.015);
  box-shadow: 
    0 20px 60px rgba(0, 0, 0, 0.5),
    inset 0 1px 0 rgba(255, 255, 255, 0.15),
    0 0 0 1px rgba(255,255,255,0.05);
  border-color: rgba(255, 255, 255, 0.15);
}

.dashboard-card:hover::before {
  transform: scaleX(1);
}

.dashboard-card:hover::after {
  opacity: 1;
}

.cpu-card {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.08) 0%, rgba(139, 92, 246, 0.04) 100%);
  border-color: rgba(59, 130, 246, 0.15);
}

.cpu-card::before {
  background: linear-gradient(90deg, #3b82f6, #8b5cf6);
}

.memory-card::before {
  background: linear-gradient(90deg, #8b5cf6, #ec4899);
}

.disk-card::before {
  background: linear-gradient(90deg, #ec4899, #f97316);
}

.processes-card::before {
  background: linear-gradient(90deg, #f97316, #eab308);
}

.cpu-history-card::before {
  background: linear-gradient(90deg, #10b981, #3b82f6);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  position: relative;
}

.card-header::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 0;
  width: 40px;
  height: 2px;
  background: linear-gradient(90deg, #3b82f6, #8b5cf6);
  border-radius: 2px;
}

.card-title {
  font-size: 1.15rem;
  font-weight: 600;
  color: #ffffff;
  display: flex;
  align-items: center;
  gap: 12px;
  letter-spacing: -0.01em;
}

.card-icon {
  font-size: 1.3rem;
  filter: drop-shadow(0 2px 8px rgba(255,255,255,0.25));
}

.card-details {
  display: flex;
  gap: 12px;
  font-size: 0.85rem;
  color: rgba(255, 255, 255, 0.65);
}

.detail-item {
  background: rgba(255, 255, 255, 0.1);
  padding: 6px 14px;
  border-radius: 20px;
  font-weight: 500;
  border: 1px solid rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(4px);
}

.chart-container {
  width: 100%;
  height: 280px;
  margin-top: 16px;
}

.processes-card .chart-container {
  height: 380px;
}

.cpu-history-card .chart-container {
  height: 320px;
}

.status-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, rgba(255,255,255,0.08) 0%, rgba(255,255,255,0.03) 100%);
  border-radius: 20px;
  padding: 18px 28px;
  backdrop-filter: blur(24px);
  border: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow: 
    0 4px 24px rgba(0, 0, 0, 0.25),
    inset 0 1px 0 rgba(255, 255, 255, 0.1);
  position: relative;
  z-index: 1;
  overflow: hidden;
}

.status-bar::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, #3b82f6, #8b5cf6, #ec4899);
}

.status-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.status-label {
  font-size: 0.85rem;
  color: rgba(255, 255, 255, 0.5);
  font-weight: 500;
}

.status-value {
  font-size: 0.9rem;
  font-weight: 600;
  color: #60a5fa;
  background: rgba(59, 130, 246, 0.15);
  padding: 4px 12px;
  border-radius: 8px;
}

/* Responsive Design */
@media (max-width: 900px) {
  .dashboard-grid {
    grid-template-columns: 1fr;
  }
  
  .cpu-card {
    grid-column: span 1;
  }
}

@media (max-width: 768px) {
  .dashboard-header {
    flex-direction: column;
    gap: 16px;
    text-align: center;
    padding: 20px;
  }
  
  .dashboard-title {
    font-size: 1.4rem;
  }
  
  .chart-container {
    height: 250px;
  }
  
  .cpu-card .chart-container {
    height: 280px;
  }
  
  .processes-card .chart-container {
    height: 320px;
  }
  
  .cpu-history-card .chart-container {
    height: 280px;
  }
  
  .status-bar {
    flex-direction: column;
    gap: 12px;
    text-align: center;
  }
  
  .card-details {
    flex-direction: column;
    gap: 8px;
  }
}

@media (max-width: 480px) {
  .system-monitor {
    padding: 12px;
  }
  
  .dashboard-card {
    padding: 16px;
  }
  
  .card-title {
    font-size: 1rem;
  }
  
  .chart-container {
    height: 220px;
  }
  
  .cpu-card .chart-container {
    height: 250px;
  }
  
  .processes-card .chart-container {
    height: 280px;
  }
  
  .cpu-history-card .chart-container {
    height: 250px;
  }
}
</style>