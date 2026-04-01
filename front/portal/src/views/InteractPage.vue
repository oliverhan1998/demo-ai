<template>
  <div class="interact-page">
    <AppBreadcrumb />
    <div class="page-container">
      <el-row :gutter="20">
        <!-- Sidebar -->
        <el-col :span="6">
          <div class="sidebar-card">
            <div class="sidebar-title">交流须知</div>
            <div class="notice-content">
              <ul class="notice-list">
                <li>请文明发言，遵守国家法律法规，不得发布违法违规内容。</li>
                <li>留言内容需与算力服务平台相关，请勿发布无关信息或广告。</li>
                <li>请勿重复提交相同或类似的留言内容。</li>
                <li>管理员将在工作日内对留言进行审核和回复，请耐心等待。</li>
                <li>请勿在留言中泄露个人隐私信息（如身份证号、银行卡号等）。</li>
                <li>平台保留对不当言论进行删除的权利。</li>
              </ul>
            </div>
          </div>
        </el-col>

        <!-- Main content -->
        <el-col :span="18">
          <div class="main-content">
            <!-- Submit form -->
            <div class="submit-section">
              <div class="submit-header" @click="toggleForm">
                <span class="submit-label">
                  <el-icon><EditPen /></el-icon>
                  我要留言
                </span>
                <el-icon class="toggle-icon" :class="{ expanded: showForm }">
                  <ArrowDown />
                </el-icon>
              </div>

              <el-collapse-transition>
                <div v-show="showForm" class="submit-form-wrapper">
                  <el-form
                    ref="formRef"
                    :model="formData"
                    :rules="formRules"
                    label-width="80px"
                    class="submit-form"
                  >
                    <el-form-item label="标题" prop="title">
                      <el-input
                        v-model="formData.title"
                        placeholder="请输入留言标题"
                        maxlength="100"
                        show-word-limit
                      />
                    </el-form-item>
                    <el-form-item label="内容" prop="content">
                      <el-input
                        v-model="formData.content"
                        type="textarea"
                        :rows="4"
                        placeholder="请输入留言内容"
                        maxlength="1000"
                        show-word-limit
                      />
                    </el-form-item>
                    <el-form-item>
                      <el-button
                        type="primary"
                        :loading="submitting"
                        @click="handleSubmit"
                      >
                        提交留言
                      </el-button>
                    </el-form-item>
                  </el-form>
                </div>
              </el-collapse-transition>
            </div>

            <!-- Search -->
            <div class="search-bar">
              <el-input
                v-model="keyword"
                placeholder="搜索留言"
                clearable
                @keyup.enter="handleSearch"
                @clear="handleSearch"
              >
                <template #append>
                  <el-button :icon="Search" @click="handleSearch" />
                </template>
              </el-input>
            </div>

            <!-- Thread list -->
            <div class="thread-list" v-loading="loading">
              <template v-if="list.length > 0">
                <div
                  v-for="item in list"
                  :key="item.id"
                  class="thread-item"
                >
                  <!-- Question -->
                  <div class="thread-question">
                    <h4 class="thread-title">{{ item.title }}</h4>
                    <p class="thread-content">{{ item.content }}</p>
                    <div class="thread-meta">
                      <span>{{ item.authorName || '匿名用户' }}</span>
                      <span>{{ item.createTime }}</span>
                    </div>
                  </div>

                  <!-- Reply -->
                  <div v-if="item.replyContent" class="thread-reply">
                    <div class="reply-label">管理员回复：</div>
                    <div class="reply-content">{{ item.replyContent }}</div>
                    <div class="reply-time">
                      {{ item.replyBy }} · {{ item.replyTime }}
                    </div>
                  </div>
                </div>
              </template>
              <EmptyState v-else-if="!loading" message="暂无留言" />
            </div>

            <PaginationBar
              :total="total"
              :page="pageNum"
              :page-size="pageSize"
              @page-change="handlePageChange"
              @size-change="handleSizeChange"
            />
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { Search, EditPen, ArrowDown } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import AppBreadcrumb from '@/components/global/AppBreadcrumb.vue'
import PaginationBar from '@/components/common/PaginationBar.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { getInteractList, submitInteract } from '@/api'
import { useUserStore } from '@/stores/user'

interface InteractThread {
  id: string
  title: string
  content: string
  authorName: string
  createTime: string
  replyContent?: string
  replyBy?: string
  replyTime?: string
}

const userStore = useUserStore()

const showForm = ref(false)
const submitting = ref(false)
const loading = ref(false)
const formRef = ref<FormInstance>()
const keyword = ref('')
const list = ref<InteractThread[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const formData = reactive({
  title: '',
  content: '',
})

const formRules: FormRules = {
  title: [
    { required: true, message: '请输入留言标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度为2-100个字符', trigger: 'blur' },
  ],
  content: [
    { required: true, message: '请输入留言内容', trigger: 'blur' },
    { min: 5, max: 1000, message: '内容长度为5-1000个字符', trigger: 'blur' },
  ],
}

function toggleForm() {
  showForm.value = !showForm.value
}

async function handleSubmit() {
  if (!userStore.isLoggedIn()) {
    ElMessage.warning('请先登录后再发表留言')
    return
  }

  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await submitInteract({
      title: formData.title,
      content: formData.content,
    })
    ElMessage.success('留言提交成功，请等待管理员回复')
    formData.title = ''
    formData.content = ''
    formRef.value.resetFields()
    showForm.value = false
    pageNum.value = 1
    await loadList()
  } catch {
    ElMessage.error('提交失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

async function loadList() {
  loading.value = true
  try {
    const params: any = { pageNum: pageNum.value, pageSize: pageSize.value }
    if (keyword.value.trim()) params.keyword = keyword.value.trim()
    const res = await getInteractList(params)
    const data = res.data || {}
    list.value = data.records || []
    total.value = data.total || 0
  } catch {
    ElMessage.error('加载留言列表失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadList()
}

function handlePageChange(page: number) {
  pageNum.value = page
  loadList()
}

function handleSizeChange(size: number) {
  pageSize.value = size
  pageNum.value = 1
  loadList()
}

onMounted(() => {
  loadList()
})
</script>

<style scoped lang="scss">
.interact-page {
  background: #f5f7fa;
  min-height: calc(100vh - 160px);
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

/* Sidebar */
.sidebar-card {
  background: #fff;
  border-radius: 4px;
  overflow: hidden;
}

.sidebar-title {
  background: #257cff;
  color: #fff;
  padding: 12px 16px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 4px 4px 0 0;
}

.notice-content {
  padding: 16px;
}

.notice-list {
  margin: 0;
  padding: 0 0 0 18px;
  list-style-type: disc;

  li {
    font-size: 13px;
    color: #606266;
    line-height: 1.8;
    margin-bottom: 6px;

    &:last-child {
      margin-bottom: 0;
    }
  }
}

/* Main content */
.main-content {
  background: #fff;
  border-radius: 4px;
  padding: 20px;
  min-height: 400px;
}

/* Submit section */
.submit-section {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  margin-bottom: 20px;
  overflow: hidden;
}

.submit-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background: #f5f7fa;
  cursor: pointer;
  transition: background 0.2s;

  &:hover {
    background: #e1e8ff;
  }
}

.submit-label {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 15px;
  font-weight: 600;
  color: #257cff;
}

.toggle-icon {
  transition: transform 0.3s;
  color: #909399;

  &.expanded {
    transform: rotate(180deg);
  }
}

.submit-form-wrapper {
  padding: 20px 16px 8px;
  border-top: 1px solid #e4e7ed;
}

.submit-form {
  max-width: 600px;
}

/* Search */
.search-bar {
  margin-bottom: 20px;

  .el-input {
    max-width: 400px;
  }
}

/* Thread list */
.thread-list {
  min-height: 200px;
}

.thread-item {
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;

  &:last-child {
    border-bottom: none;
  }
}

.thread-question {
  margin-bottom: 4px;
}

.thread-title {
  font-size: 16px;
  font-weight: 700;
  color: #303133;
  margin: 0 0 8px;
  line-height: 1.4;
}

.thread-content {
  font-size: 14px;
  color: #606266;
  margin: 0 0 8px;
  line-height: 1.6;
  word-break: break-word;
}

.thread-meta {
  font-size: 12px;
  color: #909399;
  display: flex;
  gap: 16px;
}

/* Reply */
.thread-reply {
  margin-top: 12px;
  background: #f5f7fa;
  border-left: 3px solid #257cff;
  padding: 12px;
  border-radius: 0 4px 4px 0;
}

.reply-label {
  font-size: 13px;
  font-weight: 600;
  color: #257cff;
  margin-bottom: 6px;
}

.reply-content {
  font-size: 14px;
  color: #303133;
  line-height: 1.6;
  margin-bottom: 6px;
  word-break: break-word;
}

.reply-time {
  font-size: 12px;
  color: #909399;
}
</style>
