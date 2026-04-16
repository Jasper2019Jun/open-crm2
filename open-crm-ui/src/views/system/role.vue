<template>
  <div class="page-card">
    <a-card>
      <template #title>角色管理</template>
      <template #extra>
        <a-space>
          <a-input-search 
            v-model:value="searchForm.roleName" 
            placeholder="搜索角色名称" 
            style="width: 200px"
            @search="handleSearch"
          />
          <a-button type="primary" @click="handleAdd">
            <PlusOutlined />
            新增角色
          </a-button>
        </a-space>
      </template>
      <a-table 
        :columns="columns" 
        :data-source="data" 
        :pagination="pagination" 
        row-key="id"
        :loading="loading"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'action'">
            <a-space>
              <a @click="handleEdit(record)">编辑</a>
              <a-divider type="vertical" />
              <a @click="handlePermission(record)">权限配置</a>
              <a-divider type="vertical" />
              <a-popconfirm title="确定删除该角色吗?" @confirm="handleDelete(record)">
                <a style="color: #ff4d4f">删除</a>
              </a-popconfirm>
            </a-space>
          </template>
          <template v-if="column.key === 'status'">
            <a-tag :color="record.status === 1 ? 'success' : 'default'">
              {{ record.status === 1 ? '正常' : '禁用' }}
            </a-tag>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 新增/编辑角色模态框 -->
    <a-modal
      v-model:open="roleModalVisible"
      :title="roleModalTitle"
      @ok="handleRoleSubmit"
      @cancel="roleModalVisible = false"
    >
      <a-form
        ref="roleFormRef"
        :model="roleForm"
        :rules="roleFormRules"
      >
        <a-form-item name="roleName" label="角色名称">
          <a-input v-model:value="roleForm.roleName" placeholder="请输入角色名称" />
        </a-form-item>
        <a-form-item name="roleCode" label="角色编码">
          <a-input v-model:value="roleForm.roleCode" placeholder="请输入角色编码" />
        </a-form-item>
        <a-form-item name="description" label="描述">
          <a-textarea v-model:value="roleForm.description" placeholder="请输入角色描述" rows="3" />
        </a-form-item>
        <a-form-item name="status" label="状态">
          <a-radio-group v-model:value="roleForm.status">
            <a-radio-button :value="1">正常</a-radio-button>
            <a-radio-button :value="0">禁用</a-radio-button>
          </a-radio-group>
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 权限配置模态框 -->
    <a-modal
      v-model:open="permissionModalVisible"
      title="权限配置"
      width="800px"
      @ok="handlePermissionSubmit"
      @cancel="permissionModalVisible = false"
    >
      <a-tree
        v-model:checkedKeys="checkedMenuIds"
        :tree-data="menuTree"
        checkable
        :check-strictly="false"
        :default-expand-all="true"
      />
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { PlusOutlined } from '@ant-design/icons-vue'
import { message, notification } from 'ant-design-vue'
import * as roleApi from '@/api/role'
import * as menuApi from '@/api/menu'

const searchForm = reactive({
  roleName: ''
})

const loading = ref(false)
const pagination = ref({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (total) => `共 ${total} 条`,
  onChange: (page, pageSize) => {
    pagination.value.current = page
    pagination.value.pageSize = pageSize
    loadRoles()
  }
})

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 80 },
  { title: '角色名称', dataIndex: 'roleName', key: 'roleName' },
  { title: '角色编码', dataIndex: 'roleCode', key: 'roleCode' },
  { title: '描述', dataIndex: 'description', key: 'description' },
  { title: '状态', dataIndex: 'status', key: 'status', width: 80 },
  { title: '创建时间', dataIndex: 'createTime', key: 'createTime', width: 180 },
  { title: '操作', key: 'action', width: 250 }
]

const data = ref([])

// 模态框相关
const roleModalVisible = ref(false)
const roleModalTitle = ref('新增角色')
const roleFormRef = ref(null)
const roleForm = reactive({
  id: null,
  roleName: '',
  roleCode: '',
  description: '',
  status: 1
})

const roleFormRules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }]
}

// 权限配置相关
const permissionModalVisible = ref(false)
const currentRoleId = ref(null)
const checkedMenuIds = ref([])
const menuTree = ref([])

// 加载角色列表
const loadRoles = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.value.current,
      size: pagination.value.pageSize,
      roleName: searchForm.roleName
    }
    const res = await roleApi.getRolePage(params)
    data.value = res.data.records
    pagination.value.total = res.data.total
  } catch (error) {
    message.error('加载角色列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.value.current = 1
  loadRoles()
}

// 新增角色
const handleAdd = () => {
  roleForm.id = null
  roleForm.roleName = ''
  roleForm.roleCode = ''
  roleForm.description = ''
  roleForm.status = 1
  roleModalTitle.value = '新增角色'
  roleModalVisible.value = true
}

// 编辑角色
const handleEdit = async (record) => {
  try {
    const res = await roleApi.getRoleInfo(record.id)
    Object.assign(roleForm, res.data)
    roleModalTitle.value = '编辑角色'
    roleModalVisible.value = true
  } catch (error) {
    message.error('获取角色信息失败')
  }
}

// 提交角色表单
const handleRoleSubmit = async () => {
  await roleFormRef.value.validate()
  loading.value = true
  try {
    if (roleForm.id) {
      await roleApi.updateRole(roleForm)
      message.success('角色更新成功')
    } else {
      await roleApi.saveRole(roleForm)
      message.success('角色创建成功')
    }
    roleModalVisible.value = false
    loadRoles()
  } catch (error) {
    message.error('操作失败')
  } finally {
    loading.value = false
  }
}

// 删除角色
const handleDelete = async (record) => {
  loading.value = true
  try {
    await roleApi.deleteRole(record.id)
    message.success('角色删除成功')
    loadRoles()
  } catch (error) {
    message.error('删除失败')
  } finally {
    loading.value = false
  }
}

// 权限配置
const handlePermission = async (record) => {
  currentRoleId.value = record.id
  try {
    // 加载菜单树
    const menuRes = await menuApi.getMenuTree()
    // 转换为树组件需要的格式
    menuTree.value = convertMenuToTreeData(menuRes.data)
    // 加载角色已有权限
    const roleMenuRes = await roleApi.getRoleMenuIds(record.id)
    checkedMenuIds.value = roleMenuRes.data
    permissionModalVisible.value = true
  } catch (error) {
    message.error('加载权限信息失败')
  }
}

// 提交权限配置
const handlePermissionSubmit = async () => {
  try {
    await roleApi.updateRoleMenus({
      roleId: currentRoleId.value,
      menuIds: checkedMenuIds.value
    })
    message.success('权限配置成功')
    permissionModalVisible.value = false
  } catch (error) {
    message.error('权限配置失败')
  }
}

// 转换菜单数据为树组件格式
const convertMenuToTreeData = (menus) => {
  if (!menus || menus.length === 0) {
    return []
  }
  
  return menus.map(menu => {
    const treeNode = {
      title: menu.menuName,
      key: menu.id.toString(),
      id: menu.id
    }
    
    if (menu.children && menu.children.length > 0) {
      treeNode.children = convertMenuToTreeData(menu.children)
    }
    
    return treeNode
  })
}

// 初始化
onMounted(() => {
  loadRoles()
})
</script>
