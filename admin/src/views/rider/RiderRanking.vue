<script setup>
import { ref, onMounted } from 'vue'
import { getRiderRanking } from '@/api/service'

const rankingData = ref([])

function getRankClass(rank) {
  if (rank === 1) return 'rank-gold'
  if (rank === 2) return 'rank-silver'
  if (rank === 3) return 'rank-bronze'
  return ''
}

function getRankIcon(rank) {
  if (rank <= 3) return '🏆'
  return rank
}

// 加载数据
async function loadData() {
  try {
    const res = await getRiderRanking()
    rankingData.value = res
  } catch (e) {
    // 错误已在拦截器中处理
  }
}

onMounted(() => {
  loadData().catch(() => {})
})
</script>

<template>
  <div class="rider-ranking-page animate-fade-in">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>骑手排行榜</span>
          <el-radio-group size="small" model-value="month">
            <el-radio-button value="week">本周</el-radio-button>
            <el-radio-button value="month">本月</el-radio-button>
            <el-radio-button value="all">全部</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <el-table :data="rankingData" stripe>
        <el-table-column label="排名" width="80" align="center">
          <template #default="{ row }">
            <div class="rank-cell" :class="getRankClass(row.rank)">
              {{ getRankIcon(row.rank) }}
            </div>
          </template>
        </el-table-column>

        <el-table-column label="骑手" min-width="150">
          <template #default="{ row }">
            <div class="rider-cell">
              <el-avatar :size="36" class="rider-avatar">{{ row.avatar }}</el-avatar>
              <span class="rider-name">{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="totalOrders" label="完成单量" width="120" align="center">
          <template #default="{ row }">
            <span class="num" style="font-weight: 700">{{ row.totalOrders }}</span>
          </template>
        </el-table-column>

        <el-table-column label="评分" width="100" align="center">
          <template #default="{ row }">
            <span style="color: var(--fc-warning)">⭐ {{ row.rating }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="onTimeRate" label="准时率" width="100" align="center">
          <template #default="{ row }">
            <span style="color: var(--fc-success)">{{ row.onTimeRate }}</span>
          </template>
        </el-table-column>

        <el-table-column label="收入" width="120" align="right">
          <template #default="{ row }">
            <span class="num" style="font-weight: 600; color: var(--fc-brand-600)">¥{{ row.income }}</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.rank-cell {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: grid;
  place-items: center;
  font-weight: 700;
  font-size: 16px;
  margin: 0 auto;
}

.rank-gold {
  background: linear-gradient(135deg, #FFD700, #FFA500);
  color: #fff;
  box-shadow: 0 2px 8px rgba(255, 215, 0, 0.4);
}

.rank-silver {
  background: linear-gradient(135deg, #C0C0C0, #A0A0A0);
  color: #fff;
}

.rank-bronze {
  background: linear-gradient(135deg, #CD7F32, #B8860B);
  color: #fff;
}

.rider-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.rider-avatar {
  background: linear-gradient(135deg, var(--fc-brand-400), var(--fc-brand-600));
  color: #fff;
  font-weight: 700;
  font-size: 14px;
  flex-shrink: 0;
}

.rider-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--fc-text-1);
}
</style>
