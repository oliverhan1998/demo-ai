<template>
  <div class="dashboard-page">
    <!-- Stat Cards -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <div class="stat-card stat-card--blue">
          <div class="stat-card__icon">
            <el-icon :size="48"><User /></el-icon>
          </div>
          <div class="stat-card__info">
            <div class="stat-card__number">{{ overview.userCount ?? 0 }}</div>
            <div class="stat-card__label">用户总数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-card--green">
          <div class="stat-card__icon">
            <el-icon :size="48"><Goods /></el-icon>
          </div>
          <div class="stat-card__info">
            <div class="stat-card__number">{{ overview.productCount ?? 0 }}</div>
            <div class="stat-card__label">产品总数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-card--orange">
          <div class="stat-card__icon">
            <el-icon :size="48"><ChatDotRound /></el-icon>
          </div>
          <div class="stat-card__info">
            <div class="stat-card__number">{{ overview.pendingInteractCount ?? 0 }}</div>
            <div class="stat-card__label">待回复留言</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-card--red">
          <div class="stat-card__icon">
            <el-icon :size="48"><OfficeBuilding /></el-icon>
          </div>
          <div class="stat-card__info">
            <div class="stat-card__number">{{ overview.pendingPartnerCount ?? 0 }}</div>
            <div class="stat-card__label">待审核伙伴</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- Computing Statistics Management -->
    <div class="statistics-section">
      <div class="section-header">
        <h3>算力统计数据管理</h3>
        <el-button type="primary" :loading="saving" @click="handleSave">
          保存修改
        </el-button>
      </div>
      <el-table :data="statistics" border stripe>
        <el-table-column label="统计键" prop="statKey" min-width="150">
          <template #default="{ row }">
            <el-input v-model="row.statKey" placeholder="请输入统计键" />
          </template>
        </el-table-column>
        <el-table-column label="统计值" prop="statValue" min-width="120">
          <template #default="{ row }">
            <el-input v-model="row.statValue" placeholder="请输入统计值" />
          </template>
        </el-table-column>
        <el-table-column label="单位" prop="statUnit" min-width="100">
          <template #default="{ row }">
            <el-input v-model="row.statUnit" placeholder="请输入单位" />
          </template>
        </el-table-column>
        <el-table-column label="显示标签" prop="statLabel" min-width="150">
          <template #default="{ row }">
            <el-input v-model="row.statLabel" placeholder="请输入显示标签" />
          </template>
        </el-table-column>
        <el-table-column label="排序" prop="sortOrder" width="100">
          <template #default="{ row }">
            <el-input-number v-model="row.sortOrder" :min="0" controls-position="right" style="width: 100%" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" align="center">
          <template #default="{ $index }">
            <el-button type="danger" link @click="handleRemoveRow($index)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-button class="add-row-btn" @click="handleAddRow">+ 添加一行</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { User, Goods, ChatDotRound, OfficeBuilding } from '@element-plus/icons-vue'
import { getDashboardOverview, getDashboardStatistics, updateDashboardStatistics } from '@/api'
import { ElMessage } from 'element-plus'

interface Overview {
  userCount: number
  productCount: number
  pendingInteractCount: number
  pendingPartnerCount: number
}

interface StatItem {
  id?: number
  statKey: string
  statValue: string
  statUnit: string
  statLabel: string
  sortOrder: number
}

const overview = ref<Overview>({
  userCount: 0,
  productCount: 0,
  pendingInteractCount: 0,
  pendingPartnerCount: 0
})
const statistics = ref<StatItem[]>([])
const saving = ref(false)

const fetchOverview = async () => {
  try {
    const res = await getDashboardOverview()
    overview.value = res.data
  } catch {
    // ignore
  }
}

const fetchStatistics = async () => {
  try {
    const res = await getDashboardStatistics()
    statistics.value = res.data || []
  } catch {
    // ignore
  }
}

const handleAddRow = () => {
  statistics.value.push({
    statKey: '',
    statValue: '',
    statUnit: '',
    statLabel: '',
    sortOrder: statistics.value.length
  })
}

const handleRemoveRow = (index: number) => {
  statistics.value.splice(index, 1)
}

const handleSave = async () => {
  saving.value = true
  try {
    await updateDashboardStatistics(statistics.value)
    ElMessage.success('保存成功')
    await fetchStatistics()
  } catch {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  fetchOverview()
  fetchStatistics()
})
</script>

<style scoped lang="scss">
.dashboard-page {
  padding: 20px;
}

.stat-cards {
  margin-bottom: 30px;
}

.stat-card {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transition: box-shadow 0.3s;

  &:hover {
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  }

  &__icon {
    margin-right: 20px;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  &__info {
    flex: 1;
  }

  &__number {
    font-size: 32px;
    font-weight: bold;
    line-height: 1.2;
  }

  &__label {
    font-size: 14px;
    color: #909399;
    margin-top: 4px;
  }

  &--blue {
    .stat-card__icon { color: #409eff; }
    .stat-card__number { color: #409eff; }
  }

  &--green {
    .stat-card__icon { color: #67c23a; }
    .stat-card__number { color: #67c23a; }
  }

  &--orange {
    .stat-card__icon { color: #e6a23c; }
    .stat-card__number { color: #e6a23c; }
  }

  &--red {
    .stat-card__icon { color: #f56c6c; }
    .stat-card__number { color: #f56c6c; }
  }
}

.statistics-section {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);

  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;

    h3 {
      margin: 0;
      font-size: 18px;
      color: #303133;
    }
  }
}

.add-row-btn {
  margin-top: 12px;
  width: 100%;
  border-style: dashed;
}
</style>
