<template>
  <div class="app-container">
    <div class="table-operation">
      <el-button type="primary" @click="openDialog()">新增菜单</el-button>
    </div>
    <el-table v-loading="loading" :data="tableData" border stripe row-key="id" default-expand-all :tree-props="{ children: 'children' }">
      <el-table-column prop="name" label="菜单名称" min-width="180" />
      <el-table-column prop="path" label="路由路径" width="180" />
      <el-table-column prop="icon" label="图标" width="80" />
      <el-table-column prop="sort" label="排序" width="60" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
      <template #empty><el-empty description="暂无数据" /></template>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑菜单' : '新增菜单'" width="500px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="菜单名称" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="路由路径"><el-input v-model="form.path" /></el-form-item>
        <el-form-item label="图标"><el-input v-model="form.icon" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
        <el-form-item label="父菜单"><el-input v-model="form.parentId" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMenuTree, createMenu, updateMenu, deleteMenu } from '@/api/modules/system'

const loading = ref(false); const submitLoading = ref(false); const dialogVisible = ref(false); const isEdit = ref(false)
const formRef = ref(); const tableData = ref<any[]>([])
const form = reactive({ id: null as any, name: '', path: '', icon: '', sort: 0, parentId: '' })
const rules = { name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }] }

async function fetchData() { loading.value = true; try { const res: any = await getMenuTree(); tableData.value = res || [] } catch (e) {} finally { loading.value = false } }
function openDialog(row?: any) { isEdit.value = !!row; if (row) { form.id = row.id; form.name = row.name; form.path = row.path; form.icon = row.icon; form.sort = row.sort; form.parentId = row.parentId || '' }; dialogVisible.value = true }
function resetForm() { form.id = null; form.name = ''; form.path = ''; form.icon = ''; form.sort = 0; form.parentId = '' }
async function handleSubmit() { const valid = await formRef.value?.validate().catch(() => false); if (!valid) return; submitLoading.value = true; try { if (isEdit.value) { await updateMenu(form); ElMessage.success('更新成功') } else { await createMenu(form); ElMessage.success('创建成功') }; dialogVisible.value = false; fetchData() } catch (e: any) { ElMessage.error(e.message || '操作失败') } finally { submitLoading.value = false } }
async function handleDelete(id: number) { try { await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' }); await deleteMenu(id); ElMessage.success('删除成功'); fetchData() } catch (e) {} }
onMounted(() => fetchData())
</script>
