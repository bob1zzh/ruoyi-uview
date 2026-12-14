<template>
  <div class="app-container">
    <el-tabs v-model="activeTab" @tab-change="onTabChange">
      <!-- 协议管理 -->
      <el-tab-pane label="协议管理" name="agreement">
        <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
          <el-form-item label="配置标题" prop="title">
            <el-input v-model="queryParams.title" placeholder="请输入配置标题" clearable style="width: 240px" @keyup.enter="handleQuery" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
            <el-button icon="Refresh" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button type="primary" plain icon="Plus" @click="handleAdd">新增协议</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate">修改协议</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete">删除协议</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" :columns="columns"></right-toolbar>
        </el-row>

        <el-table v-loading="loading" :data="configList" @selection-change="handleSelectionChange">
          <el-table-column type="selection" width="50" align="center" />
          <el-table-column label="ID" align="center" prop="id" v-if="columns.id.visible" width="80" />
          <el-table-column label="标题" align="center" prop="title" v-if="columns.title.visible" :show-overflow-tooltip="true" />
          <el-table-column label="内容" align="center" prop="content" v-if="columns.content.visible" :show-overflow-tooltip="true" />
          <el-table-column label="操作" align="center" width="180" class-name="small-padding fixed-width">
            <template #default="scope">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)">修改</el-button>
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
      </el-tab-pane>

      <!-- 预设头像 -->
      <el-tab-pane label="预设头像" name="avatar">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>预设小程序头像</span>
              <el-button type="primary" :loading="avatarSaving" @click="submitMiniAvatar">保存头像</el-button>
            </div>
          </template>
          <el-form label-width="100px">
            <el-form-item label="头像图片">
              <image-upload v-model="miniAvatar" :limit="1" />
              <div class="avatar-tip">用于小程序登录页 Logo，并作为新用户默认头像</div>
            </el-form-item>
          </el-form>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 添加或修改配置对话框 -->
    <el-dialog :title="title" v-model="open" width="700px" append-to-body>
      <el-form ref="configRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入配置标题" maxlength="100" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-if="form.title && form.title.includes('客服')"
            v-model="form.content"
            type="textarea"
            :rows="12"
            placeholder="请输入纯文本内容"
          />
          <Editor v-else v-model="form.content" :min-height="300" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts" name="Config">
import { listConfig, getConfig, addConfig, updateConfig, delConfig, getMiniAvatarConfig, updateMiniAvatarConfig } from "@/api/app/config";
import { ElMessageBox } from "element-plus";

const { proxy } = getCurrentInstance() as any;

const activeTab = ref("agreement");
const configList = ref<any[]>([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<any[]>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const miniAvatar = ref("");
const avatarSaving = ref(false);
const avatarLoaded = ref(false);

const columns = ref<any>({
  id: { label: "ID", visible: false },
  title: { label: "标题", visible: true },
  content: { label: "内容", visible: true },
  createTime: { label: "创建时间", visible: true },
  updateTime: { label: "更新时间", visible: true },
});

const data = reactive({
  form: {} as any,
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    title: undefined,
  },
  rules: {
    title: [{ required: true, message: "配置标题不能为空", trigger: "blur" }],
    content: [{ required: true, message: "配置内容不能为空", trigger: "blur" }],
  },
});

const { queryParams, form, rules } = toRefs(data);

function getList() {
  loading.value = true;
  listConfig(queryParams.value).then((response: any) => {
    configList.value = response.rows || [];
    total.value = response.total || 0;
    loading.value = false;
  });
}

function loadMiniAvatar() {
  getMiniAvatarConfig().then((response: any) => {
    miniAvatar.value = response.data?.avatar || "";
    avatarLoaded.value = true;
  }).catch(() => {
    miniAvatar.value = "";
    avatarLoaded.value = true;
  });
}

function onTabChange(name: string | number) {
  if (name === "avatar" && !avatarLoaded.value) {
    loadMiniAvatar();
  }
}

function submitMiniAvatar() {
  if (!miniAvatar.value) {
    proxy.$modal.msgError("请先上传头像");
    return;
  }
  avatarSaving.value = true;
  updateMiniAvatarConfig({ avatar: miniAvatar.value }).then(() => {
    proxy.$modal.msgSuccess("保存成功");
  }).finally(() => {
    avatarSaving.value = false;
  });
}

function cancel() {
  open.value = false;
  reset();
}

function reset() {
  form.value = {
    id: undefined,
    title: undefined,
    content: undefined,
  };
  proxy.resetForm("configRef");
}

function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}

function resetQuery() {
  proxy.resetForm("queryRef");
  handleQuery();
}

function handleSelectionChange(selection: any[]) {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

function handleAdd() {
  reset();
  open.value = true;
  title.value = "添加协议";
}

function handleUpdate(row?: any) {
  reset();
  const id = row?.id || ids.value;
  getConfig(id).then((response: any) => {
    form.value = response.data;
    open.value = true;
    title.value = "修改协议";
  });
}

function submitForm() {
  proxy.$refs["configRef"].validate((valid: boolean) => {
    if (valid) {
      if (form.value.id != undefined) {
        updateConfig(form.value).then(() => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addConfig(form.value).then(() => {
          proxy.$modal.msgSuccess("新增成功");
          open.value = false;
          getList();
        });
      }
    }
  });
}

function handleDelete(row?: any) {
  const configIds = row?.id !== undefined ? [row.id] : ids.value;
  ElMessageBox.confirm('是否确认删除协议编号为"' + configIds.join(",") + '"的数据项?', "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  }).then(function () {
    return delConfig(configIds);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {});
}

getList();
</script>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.avatar-tip {
  margin-top: 8px;
  color: #909399;
  font-size: 12px;
  line-height: 1.5;
}

:deep(.el-form--inline) {
  display: flex;
  flex-wrap: nowrap;
  align-items: center;
}

:deep(.el-form-item) {
  flex-shrink: 0;
  margin-right: 16px;
  white-space: nowrap;
}
</style>
