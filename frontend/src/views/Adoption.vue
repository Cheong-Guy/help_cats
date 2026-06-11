<template>
  <div class="page-card">
    <h3>领养匹配与公示</h3>

    <el-form v-if="canPublish" :inline="true" :model="postForm" class="inline-form">
      <el-form-item label="猫咪">
        <el-select v-model="postForm.catId" placeholder="选择猫咪" style="width: 200px">
          <el-option v-for="cat in cats" :key="cat.id" :label="`${cat.id} - ${cat.name || '未命名'}`" :value="cat.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="标题">
        <el-input v-model="postForm.title" style="width: 200px" />
      </el-form-item>
      <el-form-item label="内容">
        <el-input v-model="postForm.content" style="width: 300px" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="submitPost">发布领养信息</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="posts">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="catId" label="猫ID" width="80" />
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="status" label="状态" width="120" />
      <el-table-column prop="publishTime" label="发布时间" width="200" />
      <el-table-column label="操作" width="320">
        <template #default="scope">
          <el-input
            v-if="canApply && scope.row.status === 'PUBLISHED'"
            v-model="applyReasonMap[scope.row.id]"
            size="small"
            placeholder="申请理由"
            style="width: 160px; margin-right: 8px"
          />
          <el-button
            v-if="canApply && scope.row.status === 'PUBLISHED'"
            size="small"
            type="primary"
            @click="applyPost(scope.row.id)"
          >
            申请
          </el-button>
          <el-button
            v-if="canPublish && scope.row.status === 'PUBLISHED'"
            size="small"
            @click="closePost(scope.row.id)"
          >
            关闭
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-divider />

    <div class="section-title">我的申请</div>
    <el-table :data="myApplications">
      <el-table-column prop="id" label="申请ID" width="90" />
      <el-table-column prop="postId" label="帖子ID" width="90" />
      <el-table-column prop="reason" label="申请理由" />
      <el-table-column prop="status" label="状态" width="120" />
      <el-table-column prop="createdAt" label="申请时间" width="200" />
    </el-table>

    <template v-if="canReview">
      <el-divider />
      <div class="section-title">审核申请</div>
      <el-table :data="allApplications">
        <el-table-column prop="id" label="申请ID" width="90" />
        <el-table-column prop="postId" label="帖子ID" width="90" />
        <el-table-column prop="applicantId" label="申请人ID" width="100" />
        <el-table-column prop="reason" label="理由" />
        <el-table-column prop="status" label="状态" width="120" />
        <el-table-column label="审核" width="360">
          <template #default="scope">
            <template v-if="scope.row.status === 'PENDING'">
              <el-select v-model="decisionMap[scope.row.id]" size="small" style="width: 110px; margin-right: 8px">
                <el-option label="通过" value="APPROVED" />
                <el-option label="拒绝" value="REJECTED" />
              </el-select>
              <el-input
                v-model="commentMap[scope.row.id]"
                size="small"
                placeholder="审核备注"
                style="width: 130px; margin-right: 8px"
              />
              <el-button type="primary" size="small" @click="review(scope.row.id)">提交</el-button>
            </template>
            <span v-else>已审核</span>
          </template>
        </el-table-column>
      </el-table>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue';
import { useUserStore } from '../stores/user';
import { listCats } from '../api/cats';
import {
  applyAdoptionPost,
  closeAdoptionPost,
  createAdoptionPost,
  listAdoptionApplications,
  listAdoptionPosts,
  listMyAdoptionApplications,
  reviewAdoptionApplication
} from '../api/adoption';

const userStore = useUserStore();

const posts = ref([]);
const cats = ref([]);
const myApplications = ref([]);
const allApplications = ref([]);

const postForm = reactive({
  catId: null,
  title: '',
  content: ''
});

const applyReasonMap = reactive({});
const decisionMap = reactive({});
const commentMap = reactive({});

const canPublish = computed(() => ['ADMIN', 'VOLUNTEER'].includes(userStore.user?.role));
const canReview = canPublish;
const canApply = computed(() => ['ADOPTER', 'TEACHER_STUDENT'].includes(userStore.user?.role));

const loadPosts = async () => {
  const data = await listAdoptionPosts({ page: 0, size: 20 });
  posts.value = data.content || [];
};

const loadCats = async () => {
  const data = await listCats({ page: 0, size: 50 });
  cats.value = data.content || [];
};

const loadMyApplications = async () => {
  const data = await listMyAdoptionApplications({ page: 0, size: 20 });
  myApplications.value = data.content || [];
};

const loadAllApplications = async () => {
  if (!canReview.value) {
    allApplications.value = [];
    return;
  }
  const data = await listAdoptionApplications({ page: 0, size: 50 });
  allApplications.value = data.content || [];
};

const loadAll = async () => {
  await Promise.all([loadPosts(), loadCats(), loadMyApplications(), loadAllApplications()]);
};

const submitPost = async () => {
  await createAdoptionPost({
    catId: postForm.catId,
    title: postForm.title,
    content: postForm.content
  });
  postForm.catId = null;
  postForm.title = '';
  postForm.content = '';
  await loadPosts();
};

const applyPost = async (id) => {
  await applyAdoptionPost(id, {
    reason: applyReasonMap[id] || '希望参与校园流浪猫领养与照护'
  });
  applyReasonMap[id] = '';
  await Promise.all([loadPosts(), loadMyApplications()]);
};

const closePost = async (id) => {
  await closeAdoptionPost(id);
  await loadPosts();
};

const review = async (id) => {
  await reviewAdoptionApplication(id, {
    decision: decisionMap[id] || 'APPROVED',
    comment: commentMap[id] || ''
  });
  decisionMap[id] = 'APPROVED';
  commentMap[id] = '';
  await Promise.all([loadPosts(), loadAllApplications(), loadMyApplications()]);
};

onMounted(loadAll);
</script>

<style scoped>
.section-title {
  font-weight: 600;
  margin-bottom: 8px;
}

.inline-form {
  margin-bottom: 8px;
}
</style>
