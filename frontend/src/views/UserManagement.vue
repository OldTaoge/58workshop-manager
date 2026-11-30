<template>
  <div class="user-department-management">
    <el-alert
      v-if="usersError"
      :title="usersError"
      type="error"
      :closable="false"
      show-icon
    >
      <el-button
        link
        type="primary"
        :disabled="actionSaving"
        @click="refreshDeptData"
        >重新加载目录</el-button
      >
    </el-alert>
    <el-card class="directory-sync-card">
      <div class="directory-sync-header">
        <strong>门禁同步</strong
        ><el-button
          size="small"
          :loading="syncLoading"
          @click="refreshSyncStatus(true)"
          >刷新状态</el-button
        ><el-button
          size="small"
          link
          type="primary"
          @click="router.push('/access-controls')"
          >查看同步详情</el-button
        >
      </div>
      <p class="directory-note">
        成员、部门和账号状态变更后自动同步。设备执行结果以此处状态为准。
      </p>
      <el-alert
        v-if="syncError"
        :title="syncError"
        type="warning"
        :closable="false"
      />
      <div v-else class="directory-sync-items">
        <span v-for="device in syncDevices" :key="device.id"
          >{{ device.accessName }}
          <el-tag :type="syncPresentation(device).type" size="small">{{
            syncPresentation(device).text
          }}</el-tag></span
        ><span v-if="!syncDevices.length && !syncLoading">暂无门禁设备</span>
      </div>
    </el-card>
    <el-tabs v-model="activeTab">
      <!-- 用户管理标签 -->
      <el-tab-pane label="用户管理" name="users">
        <el-card>
          <template #header>
            <div class="header">
              <span style="font-weight: bold">用户列表</span>
              <div class="header-user-actions">
                <el-button
                  type="primary"
                  :disabled="writesDisabled"
                  @click="handlePreprovisionOidcUser"
                >
                  <el-icon><Plus /></el-icon>
                  <span>预置统一认证用户</span>
                </el-button>
                <el-button
                  :disabled="writesDisabled"
                  @click="handleCreateUser"
                >
                  <el-icon><Plus /></el-icon>
                  <span>新建本地用户</span>
                </el-button>
              </div>
            </div>
          </template>

          <div class="toolbar">
            <el-input
              v-model="userFilters.keyword"
              placeholder="搜索姓名、学工号、用户名、电话或邮箱"
              clearable
              aria-label="搜索用户"
            />
            <el-select
              v-model="userFilters.role"
              placeholder="全部角色"
              clearable
              aria-label="用户角色"
              ><el-option
                v-for="role in [
                  'SYSTEM_ADMIN',
                  'RESERVATION_MANAGER',
                  'RESERVATION_USER'
                ]"
                :key="role"
                :label="getRoleText(role)"
                :value="role"
            /></el-select>
            <el-select
              v-model="userFilters.dept"
              placeholder="全部部门"
              clearable
              aria-label="用户部门"
              ><el-option
                v-for="dept in departments"
                :key="dept.id"
                :label="departmentLabel(dept)"
                :value="String(dept.id)"
            /></el-select>
            <el-select
              v-model="userFilters.active"
              placeholder="全部状态"
              clearable
              aria-label="用户启用状态"
              ><el-option label="启用" value="true" /><el-option
                label="停用"
                value="false"
            /></el-select>
            <el-button
              :loading="usersLoading"
              :disabled="actionSaving"
              @click="loadUsers"
              >刷新</el-button
            ><el-button
              @click="
                Object.assign(userFilters, {
                  keyword: '',
                  role: '',
                  dept: '',
                  active: '',
                  page: 1
                })
              "
              >清空筛选</el-button
            >
          </div>
          <p class="directory-note">
            统一认证用户首次登录后自动进入目录，也可提前按学工号预置；在这里分配部门和角色。本地账号需单独设置密码。
          </p>
          <el-table
            :data="pagedUsers"
            class="directory-desktop-table"
            v-loading="usersLoading"
            border
            stripe
            style="width: 100%"
            empty-text="没有符合条件的用户"
          >
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column label="头像" width="80">
              <template #default="{ row }">
                <el-avatar :size="40" :src="row.avatarUrl" />
              </template>
            </el-table-column>
            <el-table-column prop="username" label="用户名" min-width="120" />
            <el-table-column label="学工号" min-width="120">
              <template #default="{ row }">
                {{ row.oucId || '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="fullName" label="姓名" min-width="120" />
            <el-table-column label="账号来源" width="150"
              ><template #default="{ row }"
                ><el-tag
                  size="small"
                  :type="accountSourcePresentation(row).type"
                  >{{ accountSourcePresentation(row).text }}</el-tag
                ></template
              ></el-table-column
            >
            <el-table-column prop="role" label="角色" min-width="140">
              <template #default="{ row }">
                {{ getRoleText(row.role) }}
              </template>
            </el-table-column>
            <el-table-column prop="departments" label="部门" min-width="160">
              <template #default="{ row }">
                <template
                  v-if="
                    row.departments &&
                    Array.isArray(row.departments) &&
                    row.departments.length > 0
                  "
                >
                  <el-tag
                    v-for="dept in row.departments"
                    :key="dept.id || dept"
                    size="small"
                    style="margin-right: 4px; margin-bottom: 4px"
                  >
                    {{
                      typeof dept === 'object'
                        ? departmentLabel(
                            departments.find((item) => item.id === dept.id) ||
                              dept
                          )
                        : dept
                    }}
                  </el-tag>
                </template>
                <template v-else-if="row.department">
                  <el-tag size="small">{{
                    row.department.deptName || row.department
                  }}</el-tag>
                </template>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column prop="phone" label="电话" width="140" />
            <el-table-column prop="email" label="邮箱" min-width="180" />
            <el-table-column prop="active" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.active ? 'success' : 'info'">
                  {{ row.active ? '启用' : '停用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="260" fixed="right">
              <template #default="{ row }">
                <el-button
                  size="small"
                  :disabled="writesDisabled"
                  @click="handleEditUser(row)"
                  >编辑</el-button
                >
                <el-button
                  size="small"
                  type="warning"
                  :disabled="
                    writesDisabled ||
                    isCurrentUser(row) ||
                    (row.active && lastAdministrator(row))
                  "
                  :title="
                    isCurrentUser(row)
                      ? '不能停用当前登录账号'
                      : lastAdministrator(row)
                        ? '必须保留至少一位启用管理员'
                        : ''
                  "
                  @click="handleToggleUser(row)"
                >
                  {{ row.active ? '停用' : '启用' }}
                </el-button>
                <el-button
                  size="small"
                  type="danger"
                  :disabled="
                    writesDisabled ||
                    isCurrentUser(row) ||
                    lastAdministrator(row)
                  "
                  :title="
                    isCurrentUser(row)
                      ? '不能删除当前登录账号'
                      : lastAdministrator(row)
                        ? '必须保留至少一位启用管理员'
                        : ''
                  "
                  @click="handleDeleteUser(row)"
                  >删除</el-button
                >
              </template>
            </el-table-column>
          </el-table>
          <div class="directory-mobile-cards">
            <article
              v-for="user in pagedUsers"
              :key="user.id"
              class="directory-person-card"
            >
              <div class="directory-person-heading">
                <el-avatar :size="36" :src="user.avatarUrl" />
                <div>
                  <strong>{{ user.fullName }}</strong
                  ><small
                    >{{ user.oucId ? `学工号 ${user.oucId} · ` : ''
                    }}{{ user.username }} ·
                    {{ accountSourcePresentation(user).text }}</small
                  >
                </div>
                <el-tag size="small" :type="user.active ? 'success' : 'info'">{{
                  user.active ? '启用' : '停用'
                }}</el-tag>
              </div>
              <p class="directory-note">{{ getRoleText(user.role) }}</p>
              <p class="directory-person-departments">
                {{
                  user.departments
                    ?.map((dept) =>
                      departmentLabel(
                        departments.find((item) => item.id === dept.id) || dept
                      )
                    )
                    .join('；') || '未加入部门'
                }}
              </p>
              <p v-if="user.phone || user.email" class="directory-note">
                {{ [user.phone, user.email].filter(Boolean).join(' · ') }}
              </p>
              <div class="directory-person-actions">
                <el-button
                  size="small"
                  :disabled="writesDisabled"
                  @click="handleEditUser(user)"
                  >编辑</el-button
                ><el-button
                  size="small"
                  :disabled="
                    writesDisabled ||
                    isCurrentUser(user) ||
                    (user.active && lastAdministrator(user))
                  "
                  @click="handleToggleUser(user)"
                  >{{ user.active ? '停用' : '启用' }}</el-button
                ><el-button
                  size="small"
                  type="danger"
                  plain
                  :disabled="
                    writesDisabled ||
                    isCurrentUser(user) ||
                    lastAdministrator(user)
                  "
                  @click="handleDeleteUser(user)"
                  >删除</el-button
                >
              </div>
            </article>
            <el-empty
              v-if="!pagedUsers.length"
              :description="
                usersLoading ? '正在加载用户' : '没有符合条件的用户'
              "
            />
          </div>
          <div class="pagination-row">
            <el-pagination
              v-model:current-page="userFilters.page"
              :total="filteredUsers.length"
              :page-size="20"
              layout="total, prev, pager, next"
            />
          </div>
        </el-card>
      </el-tab-pane>

      <!-- 部门管理标签 -->
      <el-tab-pane label="部门管理" name="departments">
        <!-- 页面头部 -->
        <el-card class="header-card">
          <div class="header-wrapper">
            <h3>部门结构</h3>
            <div class="header-actions">
              <el-button
                type="primary"
                :disabled="writesDisabled"
                @click="handleAddDept()"
                :icon="Plus"
              >
                新建顶级部门
              </el-button>
              <el-button
                :loading="directoryLoading"
                :disabled="actionSaving"
                @click="refreshDeptData"
                :icon="Refresh"
              >
                刷新
              </el-button>
            </div>
          </div>
        </el-card>

        <!-- 主要内容区 -->
        <div class="main-content">
          <!-- 左侧部门树 -->
          <el-card class="tree-card">
            <template #header>
              <div class="tree-header">
                <span>部门结构</span>
                <el-input
                  v-model="searchKeyword"
                  placeholder="搜索部门"
                  class="search-input"
                  :prefix-icon="Search"
                  @input="handleDeptSearch"
                  clearable
                />
              </div>
            </template>

            <el-tree
              :data="departmentTree"
              :props="treeProps"
              :expand-on-click-node="false"
              :default-expand-all="expandAll"
              :filter-node-method="filterNode"
              node-key="id"
              ref="treeRef"
              highlight-current
              :inert="writesDisabled ? '' : undefined"
              @node-click="handleNodeClick"
            >
              <template #default="{ node, data }">
                <div class="custom-tree-node">
                  <span class="node-label">
                    <el-icon
                      v-if="
                        data.childDepartments && data.childDepartments.length
                      "
                    >
                      <Folder />
                    </el-icon>
                    <el-icon v-else>
                      <Document />
                    </el-icon>
                    {{ data.deptName }}
                  </span>
                  <span class="node-actions">
                    <el-tag size="small" v-if="data.userCount > 0">
                      {{ data.userCount }}人
                    </el-tag>
                    <el-tag size="small" type="warning" v-if="!data.active">
                      已停用
                    </el-tag>
                  </span>
                </div>
              </template>
            </el-tree>
          </el-card>

          <!-- 右侧详情区 -->
          <el-card
            class="detail-card"
            v-if="selectedDepartment"
            v-loading="detailLoading || directoryLoading"
          >
            <template #header>
              <div class="detail-header">
                <h3>{{ selectedDepartment.deptName }}</h3>
                <div class="detail-actions">
                  <el-button
                    size="small"
                    :disabled="
                      writesDisabled ||
                      !detailReady ||
                      !departmentAvailable(selectedDepartment)
                    "
                    @click="handleAddDept(selectedDepartment.id)"
                    >添加子部门</el-button
                  >
                  <el-button
                    type="primary"
                    size="small"
                    :disabled="writesDisabled || !detailReady"
                    @click="handleEditDept(selectedDepartment)"
                  >
                    编辑
                  </el-button>
                  <el-button
                    :type="selectedDepartment.active ? 'warning' : 'success'"
                    size="small"
                    :disabled="
                      writesDisabled ||
                      !detailReady ||
                      (!selectedDepartment.active &&
                        !parentAvailable(selectedDepartment))
                    "
                    @click="handleToggleDeptStatus(selectedDepartment)"
                  >
                    {{ selectedDepartment.active ? '停用' : '启用' }}
                  </el-button>
                  <el-button
                    type="danger"
                    size="small"
                    :disabled="writesDisabled || !detailReady"
                    @click="handleDeleteDept(selectedDepartment)"
                  >
                    删除
                  </el-button>
                </div>
              </div>
            </template>

            <el-alert
              v-if="detailError"
              :title="detailError"
              type="error"
              :closable="false"
              ><el-button
                link
                type="primary"
                :disabled="directoryLoading"
                @click="fetchDetail(selectedDepartmentId)"
                >重试详情</el-button
              ></el-alert
            >
            <el-alert
              v-if="!parentAvailable(selectedDepartment)"
              title="上级部门已停用，请先启用上级。该分支暂不授予部门门禁权限。"
              type="warning"
              :closable="false"
            />
            <el-alert
              v-if="
                selectedDepartment.manager && !selectedDepartment.manager.active
              "
              title="当前负责人已停用，请重新指定负责人。"
              type="warning"
              :closable="false"
            />

            <!-- 部门基本信息 -->
            <el-descriptions :column="1" border class="info-section">
              <el-descriptions-item label="部门编码">
                {{ selectedDepartment.deptCode }}
              </el-descriptions-item>
              <el-descriptions-item label="部门层级">
                第 {{ selectedDepartment.level }} 级
              </el-descriptions-item>
              <el-descriptions-item label="上级部门">
                {{ selectedDepartment.parentDepartment?.deptName || '无' }}
              </el-descriptions-item>
              <el-descriptions-item label="部门负责人">
                {{ selectedDepartment.manager?.fullName || '未设置' }}
                <small class="directory-note"
                  >负责人不自动获得系统管理角色</small
                >
              </el-descriptions-item>
              <el-descriptions-item label="联系电话">
                {{ selectedDepartment.phone || '未设置' }}
              </el-descriptions-item>
              <el-descriptions-item label="办公地址">
                {{ selectedDepartment.address || '未设置' }}
              </el-descriptions-item>
              <el-descriptions-item label="部门描述">
                {{ selectedDepartment.description || '无' }}
              </el-descriptions-item>
              <el-descriptions-item label="创建时间">
                {{ formatDate(selectedDepartment.createdAt) }}
              </el-descriptions-item>
              <el-descriptions-item label="更新时间">
                {{ formatDate(selectedDepartment.updatedAt) }}
              </el-descriptions-item>
            </el-descriptions>

            <!-- 统计信息 -->
            <div class="stats-section" v-if="detailReady">
              <h4>统计信息</h4>
              <el-row :gutter="20">
                <el-col :xs="24" :sm="8" style="margin-bottom: 10px">
                  <el-statistic
                    title="直属成员"
                    :value="selectedDepartment.userCount"
                  />
                </el-col>
                <el-col :xs="24" :sm="8" style="margin-bottom: 10px">
                  <el-statistic
                    title="子部门数"
                    :value="selectedDepartment.childCount"
                  />
                </el-col>
                <el-col :xs="24" :sm="8" style="margin-bottom: 10px">
                  <el-statistic
                    title="含子部门人数（去重）"
                    :value="statistics.totalUserCount"
                  />
                </el-col>
              </el-row>
            </div>

            <!-- 部门成员列表 -->
            <div class="members-section" v-if="detailReady">
              <div class="section-header">
                <h4>部门成员</h4>
                <el-button
                  size="small"
                  :disabled="
                    writesDisabled ||
                    !detailReady ||
                    !departmentAvailable(selectedDepartment)
                  "
                  @click="handleAddDeptUsers"
                >
                  添加成员
                </el-button>
              </div>
              <p class="directory-note">
                支持一人多部门。添加或移除仅改变本部门归属，其他部门保留。
              </p>
              <el-table
                :data="departmentUsers"
                class="directory-desktop-table"
                style="width: 100%"
                border
                stripe
              >
                <el-table-column prop="username" label="用户名" width="120" />
                <el-table-column prop="fullName" label="姓名" width="120" />
                <el-table-column label="状态" width="90"
                  ><template #default="{ row }"
                    ><el-tag
                      :type="row.active ? 'success' : 'info'"
                      size="small"
                      >{{ row.active ? '启用' : '停用' }}</el-tag
                    ></template
                  ></el-table-column
                >
                <el-table-column prop="role" label="角色" min-width="140">
                  <template #default="scope">
                    <el-tag :type="getRoleType(scope.row.role)">
                      {{ getRoleLabel(scope.row.role) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="phone" label="电话" width="140" />
                <el-table-column prop="email" label="邮箱" min-width="180" />
                <el-table-column label="操作" width="140">
                  <template #default="scope">
                    <el-button
                      type="danger"
                      size="small"
                      text
                      :disabled="writesDisabled || !detailReady"
                      @click="handleRemoveDeptUser(scope.row)"
                    >
                      从本部门移除
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
              <div class="directory-mobile-cards">
                <article
                  v-for="user in departmentUsers"
                  :key="user.id"
                  class="directory-person-card"
                >
                  <strong>{{ user.fullName }}</strong>
                  <p class="directory-note">
                    {{ user.username }} · {{ getRoleLabel(user.role) }} ·
                    {{ user.active ? '启用' : '停用' }}
                  </p>
                  <el-button
                    size="small"
                    type="danger"
                    plain
                    :disabled="writesDisabled || !detailReady"
                    @click="handleRemoveDeptUser(user)"
                    >从本部门移除</el-button
                  >
                </article>
                <el-empty
                  v-if="!departmentUsers.length"
                  description="该部门暂无直属成员"
                />
              </div>
            </div>
          </el-card>

          <!-- 右侧占位提示 -->
          <el-card class="detail-card empty-state" v-else>
            <el-empty description="请选择一个部门查看详情" />
          </el-card>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 用户编辑对话框 -->
    <ManagementDialog
      v-model="userDialogVisible"
      :title="userDialogTitle"
      :steps="userSteps"
      :validate-step="validateUserStep"
      :busy="actionSaving || avatarUploading"
      :error="managementError"
      :summary="
        userForm.fullName || userForm.oucId || userForm.username || '未命名用户'
      "
      :summary-detail="`${(editingPendingOidc ? userForm.oucId || '待填写学工号' : userForm.username || '待填写用户名')} · ${getRoleLabel(userForm.role)}`"
      submit-label="保存用户"
      @submit="handleSaveUser"
    >
      <template #default="{ step }">
        <el-form :model="userForm" label-position="top" @submit.prevent>
          <el-alert
            v-if="editingPendingOidc"
            title="按学工号（ouc_id）在用户首次统一认证登录时自动认领绑定；不可用于本地密码登录。此处上传的照片在首次登录后不会被认证平台证件照覆盖。"
            type="info"
            :closable="false"
          />
          <el-alert
            v-else-if="editingActiveOidc"
            title="此账号由统一认证平台维护学工号、用户名、姓名、邮箱和密码；这里可以设置部门、电话和系统角色。"
            type="info"
            :closable="false"
          />
          <section class="management-grid" v-show="step === 0">
            <template v-if="editingPendingOidc">
              <el-form-item label="学工号" required>
                <el-input
                  v-model="userForm.oucId"
                  :maxlength="50"
                  placeholder="与统一认证 ouc_id 一致的学工号"
                />
              </el-form-item>
              <el-form-item label="姓名" required>
                <el-input
                  v-model="userForm.fullName"
                  :maxlength="100"
                  placeholder="用户姓名"
                />
              </el-form-item>
              <el-form-item
                v-if="!userForm.id"
                label="照片 / 门禁人脸（选填，一步上传）"
                class="management-wide"
              >
                <div class="avatar-upload-row">
                  <el-avatar :size="80" :src="displayedAvatarUrl" />
                  <el-upload
                    :auto-upload="false"
                    :show-file-list="false"
                    :on-change="handlePendingAvatarSelect"
                    accept="image/jpeg,image/png,image/gif,image/webp"
                  >
                    <el-button type="primary">{{
                      pendingAvatarFile ? '重新选择照片' : '选择照片'
                    }}</el-button>
                  </el-upload>
                  <el-button
                    v-if="pendingAvatarFile"
                    @click="clearPendingAvatar"
                    >移除已选照片</el-button
                  >
                </div>
                <p class="management-help">
                  支持 JPG、PNG、GIF、WebP（不超过
                  5MB），保存时一步创建账号并上传；首次统一认证登录不会被覆盖。
                </p>
              </el-form-item>
            </template>
            <template v-else>
              <el-form-item label="用户名" required>
                <el-input
                  v-model="userForm.username"
                  :readonly="editingActiveOidc"
                  :maxlength="50"
                  placeholder="用于登录的用户名"
                />
              </el-form-item>
              <el-form-item label="姓名" required>
                <el-input
                  v-model="userForm.fullName"
                  :readonly="editingActiveOidc"
                  :maxlength="100"
                  placeholder="用户姓名"
                />
              </el-form-item>
              <el-form-item label="学工号（选填）" class="management-wide">
                <el-input
                  v-model="userForm.oucId"
                  :readonly="editingActiveOidc"
                  :maxlength="50"
                  placeholder="可选，用于匹配统一认证 ouc_id"
                />
              </el-form-item>
              <template v-if="!userForm.id">
                <el-form-item label="密码" required>
                  <el-input
                    v-model="userForm.password"
                    placeholder="设置登录密码"
                    type="password"
                    show-password
                  />
                </el-form-item>
                <el-form-item label="确认密码" required>
                  <el-input
                    v-model="userForm.confirmPassword"
                    placeholder="再次输入密码"
                    type="password"
                    show-password
                  />
                </el-form-item>
              </template>
              <template v-else-if="editingLocal">
                <el-form-item label="密码设置" class="management-wide">
                  <el-switch v-model="changePassword" active-text="修改密码" />
                </el-form-item>
                <template v-if="changePassword">
                  <el-form-item label="新密码" required>
                    <el-input
                      v-model="userForm.newPassword"
                      placeholder="设置新的登录密码"
                      type="password"
                      show-password
                    />
                  </el-form-item>
                  <el-form-item label="确认新密码" required>
                    <el-input
                      v-model="userForm.confirmNewPassword"
                      placeholder="再次输入新密码"
                      type="password"
                      show-password
                    />
                  </el-form-item>
                </template>
              </template>
            </template>
          </section>
          <section class="management-grid" v-show="step === 1">
            <el-form-item label="邮箱（选填）">
              <el-input
                v-model="userForm.email"
                :readonly="editingActiveOidc"
                :maxlength="100"
                placeholder="联系邮箱"
              />
            </el-form-item>
            <el-form-item label="电话（选填）">
              <el-input
                v-model="userForm.phone"
                :maxlength="20"
                placeholder="联系电话"
              />
            </el-form-item>
            <el-form-item label="所属部门（选填）">
              <el-select
                v-model="userForm.departmentIds"
                placeholder="选择部门，可多选"
                multiple
                filterable
                clearable
              >
                <el-option
                  v-for="dept in departments"
                  :key="dept.id"
                  :label="departmentLabel(dept)"
                  :disabled="
                    !departmentAvailable(dept) &&
                    !userForm.departmentIds.includes(dept.id)
                  "
                  :value="dept.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="角色" required>
              <el-select v-model="userForm.role" :disabled="editingLastAdmin">
                <el-option label="系统管理员" value="SYSTEM_ADMIN" />
                <el-option
                  label="预约与使用管理员"
                  value="RESERVATION_MANAGER"
                />
                <el-option label="预约使用用户" value="RESERVATION_USER" />
              </el-select>
              <small class="directory-note">{{
                editingLastAdmin
                  ? '必须保留至少一位启用的系统管理员'
                  : '部门负责人和系统角色分别设置；降为普通用户后管理范围暂不生效，原分配保留'
              }}</small>
            </el-form-item>
            <el-form-item
              v-if="!creatingPreprovisionOidc"
              label="头像（选填）"
              class="management-wide"
            >
              <div class="avatar-upload-row">
                <el-avatar :size="80" :src="displayedAvatarUrl" />
                <el-upload
                  v-if="userForm.id"
                  :action="uploadUrl"
                  :show-file-list="false"
                  :on-success="handleAvatarSuccess"
                  :on-error="handleAvatarError"
                  :before-upload="beforeAvatarUpload"
                  accept="image/jpeg,image/png,image/gif,image/webp"
                >
                  <el-button type="primary" :loading="avatarUploading"
                    >上传头像</el-button
                  >
                </el-upload>
                <template v-else>
                  <el-upload
                    :auto-upload="false"
                    :show-file-list="false"
                    :on-change="handlePendingAvatarSelect"
                    accept="image/jpeg,image/png,image/gif,image/webp"
                  >
                    <el-button type="primary">{{
                      pendingAvatarFile ? '重新选择照片' : '选择照片'
                    }}</el-button>
                  </el-upload>
                  <el-button
                    v-if="pendingAvatarFile"
                    @click="clearPendingAvatar"
                    >移除已选照片</el-button
                  >
                </template>
              </div>
              <p class="management-help">
                {{
                  userForm.id
                    ? '头像上传成功后立即生效。'
                    : '支持 JPG、PNG、GIF、WebP（不超过 5MB），保存时一步创建并上传。'
                }}
              </p>
            </el-form-item>
          </section>
        </el-form>
      </template>
    </ManagementDialog>

    <!-- 部门编辑对话框 -->
    <ManagementDialog
      v-model="deptDialogVisible"
      :title="deptDialogTitle"
      :steps="departmentSteps"
      :validate-step="validateDepartmentStep"
      :busy="actionSaving"
      :error="managementError"
      :summary="deptForm.deptName || '未命名部门'"
      :summary-detail="`${deptForm.deptCode || '待填写编码'} · ${deptForm.active ? '启用' : '停用'}`"
      submit-label="保存部门"
      @submit="handleSaveDept"
    >
      <template #default="{ step }">
        <el-form
          :model="deptForm"
          label-position="top"
          @submit.prevent
          ref="deptFormRef"
          :rules="deptRules"
        >
          <section class="management-grid" v-show="step === 0">
            <el-form-item label="部门编码" prop="deptCode">
              <el-input
                v-model="deptForm.deptCode"
                :maxlength="50"
                placeholder="部门唯一编码"
              />
            </el-form-item>
            <el-form-item label="部门名称" prop="deptName">
              <el-input
                v-model="deptForm.deptName"
                :maxlength="100"
                placeholder="部门名称"
              />
            </el-form-item>
            <el-form-item label="上级部门" prop="parentDepartment">
              <el-tree-select
                v-model="deptForm.parentId"
                :data="departmentTreeForSelect"
                :props="{
                  label: 'deptName',
                  value: 'id',
                  children: 'childDepartments'
                }"
                :render-after-expand="false"
                placeholder="选择上级部门（留空为顶级部门）"
                clearable
                check-strictly
                style="width: 100%"
              />
              <small class="directory-note">{{
                departments.find((item) => item.id === deptForm.parentId)
                  ?.fullPath || '留空表示顶级部门'
              }}</small>
            </el-form-item>
            <el-form-item label="部门负责人（选填）">
              <el-select
                v-model="deptForm.managerId"
                placeholder="选择负责人"
                clearable
                filterable
                style="width: 100%"
              >
                <el-option
                  v-for="user in allUsers"
                  :key="user.id"
                  :label="`${user.fullName} (${user.username})${user.active ? '' : '（已停用）'}`"
                  :value="user.id"
                  :disabled="!user.active"
                />
              </el-select>
              <small class="directory-note"
                >可选启用用户；负责人不自动加入部门，也不自动获得系统管理角色。</small
              >
            </el-form-item>
            <el-form-item label="状态">
              <el-switch
                v-model="deptForm.active"
                active-text="启用"
                inactive-text="停用"
              />
              <small class="directory-note"
                >停用会连同全部子部门停用，并撤销该分支授予的门禁权限；启用只恢复当前部门。</small
              >
            </el-form-item>
          </section>
          <section class="management-grid" v-show="step === 1">
            <el-form-item label="联系电话（选填）">
              <el-input
                v-model="deptForm.phone"
                :maxlength="20"
                placeholder="部门联系电话"
              />
            </el-form-item>
            <el-form-item label="排序号">
              <el-input-number
                v-model="deptForm.sortOrder"
                :min="0"
                :max="999"
                :precision="0"
              />
            </el-form-item>
            <el-form-item label="办公地址（选填）" class="management-wide">
              <el-input
                v-model="deptForm.address"
                :maxlength="200"
                placeholder="部门办公地址"
              />
            </el-form-item>
            <el-form-item label="部门描述（选填）" class="management-wide">
              <el-input
                v-model="deptForm.description"
                placeholder="补充部门职责或说明"
                type="textarea"
                :rows="3"
                :maxlength="255"
                show-word-limit
              />
            </el-form-item>
          </section>
        </el-form>
      </template>
    </ManagementDialog>

    <!-- 部门用户选择对话框 -->
    <ManagementDialog
      v-model="deptUserDialogVisible"
      title="添加部门成员"
      :busy="actionSaving"
      :error="managementError"
      :summary="selectedDepartment?.deptName"
      :summary-detail="`已选 ${selectedDeptUsers.length} 位成员`"
      :validate-step="validateMembers"
      description="仅列出启用且尚未加入本部门的用户。添加后保留其原部门归属，相关门禁权限会在后台同步。"
      submit-label="添加选中成员"
      @submit="handleAddSelectedDeptUsers"
    >
      <template #default="{ step }">
        <ResourcePicker
          v-model="selectedMemberIds"
          :options="
            availableUsers.map((u) => ({
              id: u.id,
              label: `${u.fullName || u.username} (${u.username}) · ${getRoleLabel(u.role)}`
            }))
          "
        />
      </template>
    </ManagementDialog>
    <el-dialog
      v-model="dependencyDialogVisible"
      :title="dependencyTitle"
      width="min(640px, 94vw)"
      class="dependency-dialog"
    >
      <p>以下关联需要先处理。有历史记录时，建议停用并保留记录。</p>
      <div
        v-for="dependency in dependencies"
        :key="dependency.label"
        class="dependency-row"
      >
        <div>
          <strong>{{ dependency.label }}（{{ dependency.count }}）</strong>
          <p>{{ dependency.guidance }}</p>
        </div>
        <el-button link type="primary" @click="openDependency(dependency.path)"
          >前往处理</el-button
        >
      </div>
      <template #footer
        ><el-button @click="dependencyDialogVisible = false"
          >知道了</el-button
        ></template
      >
    </el-dialog>
  </div>
</template>

<script setup>
import ResourcePicker from '@/components/ResourcePicker.vue'
import ManagementDialog from '@/components/ManagementDialog.vue'
import {
  ElAlert,
  ElAvatar,
  ElButton,
  ElCard,
  ElCol,
  ElDescriptions,
  ElDescriptionsItem,
  ElDialog,
  ElEmpty,
  ElForm,
  ElFormItem,
  ElIcon,
  ElInput,
  ElInputNumber,
  ElOption,
  ElPagination,
  ElRow,
  ElSelect,
  ElStatistic,
  ElSwitch,
  ElTabPane,
  ElTable,
  ElTableColumn,
  ElTabs,
  ElTag,
  ElTree,
  ElTreeSelect,
  ElUpload,
  ElMessage,
  ElMessageBox
} from 'element-plus'
import { ref, onMounted, onUnmounted, computed, watch, nextTick } from 'vue'
import {
  Plus,
  Refresh,
  Search,
  Folder,
  Document
} from '@element-plus/icons-vue'
import { useSingleFlight } from '@/composables/useSingleFlight'
import { useRouteFilters } from '@/composables/useRouteFilters'
import { notifyError, errorText, formatDateTime } from '@/utils/ux'
import {
  createLatestRequest,
  buildDepartmentTree,
  departmentEnabled,
  localAccount,
  pendingOidcAccount,
  accountSourcePresentation,
  departmentLabel,
  descendantCount,
  syncPresentation
} from '@/utils/directory'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import {
  getUsers,
  createUser,
  preprovisionOidcUser,
  uploadUserAvatar,
  updateUser,
  deleteUser,
  updateUserStatus,
  getUserDeletionCheck
} from '@/api/users'
import {
  getDepartments,
  getDepartment,
  getDepartmentUsers,
  getDepartmentStatistics,
  createDepartment,
  updateDepartment,
  updateDepartmentStatus,
  deleteDepartment,
  moveUsersToDepartment,
  removeUsersFromDepartment,
  getDepartmentDeletionCheck
} from '@/api/departments'
import { getDirectorySyncStatus } from '@/api/accessControls'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const { busy: actionSaving, guard: guardAction } = useSingleFlight()
const isSystemAdmin = computed(
  () => authStore.state.user?.role === 'SYSTEM_ADMIN'
)
const activeTab = computed({
  get: () => (route.query.tab === 'departments' ? 'departments' : 'users'),
  set: (value) => router.push({ query: { ...route.query, tab: value } })
})
const userFilters = useRouteFilters({
  keyword: '',
  role: '',
  dept: '',
  active: '',
  page: 1
})
const users = ref([])
const departments = ref([])
const departmentTree = computed(() => buildDepartmentTree(departments.value))
const directoryLoading = ref(false)
const usersLoading = directoryLoading
const usersError = ref('')
const directoryReady = ref(false)
const selectedDepartment = ref(null)
const selectedDepartmentId = ref(null)
const departmentUsers = ref([])
const statistics = ref({})
const detailLoading = ref(false)
const detailReady = ref(false)
const detailError = ref('')
const managementError = ref('')
const treeRef = ref()
const searchKeyword = ref('')
const expandAll = ref(false)
const treeProps = { children: 'childDepartments', label: 'deptName' }
const directoryRequests = createLatestRequest()
const detailRequests = createLatestRequest()
const syncRequests = createLatestRequest()
let disposed = false
let syncTimer
let syncDeadline = 0
const syncDevices = ref([])
const syncError = ref('')
const syncLoading = ref(false)
const writesDisabled = computed(
  () =>
    actionSaving.value ||
    directoryLoading.value ||
    !directoryReady.value ||
    !!usersError.value
)
const allUsers = users
const filteredUsers = computed(() =>
  users.value.filter((user) => {
    const keyword = userFilters.keyword.trim().toLowerCase()
    return (
      (!keyword ||
        [
          user.fullName,
          user.oucId,
          user.username,
          user.phone,
          user.email
        ].some((value) => value?.toLowerCase().includes(keyword))) &&
      (!userFilters.role || user.role === userFilters.role) &&
      (!userFilters.active || String(user.active) === userFilters.active) &&
      (!userFilters.dept ||
        user.departments?.some((dept) => String(dept.id) === userFilters.dept))
    )
  })
)
const pagedUsers = computed(() =>
  filteredUsers.value.slice((userFilters.page - 1) * 20, userFilters.page * 20)
)
watch(
  () => filteredUsers.value.length,
  (count) => {
    if ((userFilters.page - 1) * 20 >= count)
      userFilters.page = Math.max(1, Math.ceil(count / 20))
  }
)

const blankUser = (authProvider = 'LOCAL') => ({
  id: null,
  username: '',
  oucId: '',
  fullName: '',
  password: '',
  confirmPassword: '',
  newPassword: '',
  confirmNewPassword: '',
  email: '',
  phone: '',
  departmentIds: [],
  role: 'RESERVATION_USER',
  active: true,
  avatarUrl: '',
  authProvider
})
const userForm = ref(blankUser())
const userDialogVisible = ref(false)
const userDialogTitle = ref('新建本地用户')
const changePassword = ref(false)
const avatarUploading = ref(false)
const pendingAvatarFile = ref(null)
const pendingAvatarPreviewUrl = ref('')
const displayedAvatarUrl = computed(
  () => pendingAvatarPreviewUrl.value || userForm.value.avatarUrl || ''
)
const clearPendingAvatar = () => {
  if (pendingAvatarPreviewUrl.value) {
    URL.revokeObjectURL(pendingAvatarPreviewUrl.value)
  }
  pendingAvatarFile.value = null
  pendingAvatarPreviewUrl.value = ''
}
const allowedAvatarTypes = new Set([
  'image/jpeg',
  'image/png',
  'image/gif',
  'image/webp'
])
const allowedAvatarExts = /\.(jpe?g|png|gif|webp)$/i
const validateAvatarFile = (rawFile) => {
  if (!rawFile) return false
  const typeOk = rawFile.type
    ? allowedAvatarTypes.has(rawFile.type.toLowerCase())
    : allowedAvatarExts.test(rawFile.name || '')
  if (!typeOk) {
    ElMessage.error('只允许上传 JPG、PNG、GIF 或 WebP 图片')
    return false
  }
  if (rawFile.size > 5 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}
const handlePendingAvatarSelect = (uploadFile) => {
  const rawFile = uploadFile?.raw
  if (!validateAvatarFile(rawFile)) return
  clearPendingAvatar()
  pendingAvatarFile.value = rawFile
  pendingAvatarPreviewUrl.value = URL.createObjectURL(rawFile)
}
const editingLocal = computed(() => localAccount(userForm.value))
const editingPendingOidc = computed(() => pendingOidcAccount(userForm.value))
const editingActiveOidc = computed(
  () => !editingLocal.value && !editingPendingOidc.value
)
const creatingPreprovisionOidc = computed(
  () => !userForm.value.id && editingPendingOidc.value
)
const enabledAdministrators = computed(() =>
  users.value.filter((user) => user.active && user.role === 'SYSTEM_ADMIN')
)
const lastAdministrator = (user) =>
  user.active &&
  user.role === 'SYSTEM_ADMIN' &&
  enabledAdministrators.value.length <= 1
const editingLastAdmin = computed(
  () => !!userForm.value.id && lastAdministrator(userForm.value)
)
const isCurrentUser = (user) => user.id === authStore.state.user?.id
const userSteps = computed(() =>
  creatingPreprovisionOidc.value
    ? [
        {
          title: '学工号与照片',
          description: '填写学工号与姓名，可选一步上传门禁人脸照片'
        },
        {
          title: '角色与归属',
          description: '预分配角色、部门与联系方式'
        }
      ]
    : [
        {
          title: '账号与身份',
          description:
            '本地账号设置登录信息；待激活统一认证账号按学工号匹配，已激活账号由认证平台维护'
        },
        { title: '联系与归属', description: '设置联系方式、部门、角色和头像' }
      ]
)
const validateUserStep = (step) => {
  const form = userForm.value
  const pendingOidc = pendingOidcAccount(form)
  if (step === 0) {
    if (pendingOidc) {
      if (!form.oucId?.trim() || !form.fullName?.trim())
        return '请填写学工号和姓名'
      if (form.oucId.trim().length > 50 || form.fullName.trim().length > 100)
        return '学工号最多50个字符，姓名最多100个字符'
      return true
    }
    if (!form.username?.trim() || !form.fullName?.trim())
      return '请填写用户名和姓名'
    if (form.username.trim().length > 50 || form.fullName.trim().length > 100)
      return '用户名最多50个字符，姓名最多100个字符'
    if ((form.oucId?.trim().length || 0) > 50) return '学工号最多50个字符'
    const password = form.id
      ? changePassword.value
        ? form.newPassword
        : null
      : form.password
    const confirmation = form.id
      ? form.confirmNewPassword
      : form.confirmPassword
    if (
      password !== null &&
      (!password?.trim() || password.length > 200 || password !== confirmation)
    )
      return '密码不能为空白、最多200个字符，并请确认两次输入一致'
  } else {
    if (form.email?.trim() && !/^[^\s@]+@[^\s@]+$/.test(form.email.trim()))
      return '请输入有效邮箱'
    if (
      (form.email?.trim().length || 0) > 100 ||
      (form.phone?.trim().length || 0) > 20
    )
      return '邮箱最多100个字符，电话最多20个字符'
    if (!form.role) return '请选择角色'
  }
  return true
}
const uploadUrl = computed(() =>
  userForm.value.id ? `/api/users/${userForm.value.id}/avatar` : ''
)

const blankDepartment = (parentId) => ({
  id: null,
  deptCode: '',
  deptName: '',
  description: '',
  parentId,
  managerId: null,
  sortOrder: 0,
  phone: '',
  address: '',
  active: true
})
const deptForm = ref(blankDepartment(null))
const deptFormRef = ref()
const deptDialogVisible = ref(false)
const deptDialogTitle = ref('新建顶级部门')
const deptUserDialogVisible = ref(false)
const selectedDeptUsers = ref([])
const memberDepartmentId = ref(null)
const availableUsers = computed(() => {
  const current = new Set(departmentUsers.value.map((user) => user.id))
  return users.value.filter((user) => user.active && !current.has(user.id))
})
const selectedMemberIds = computed({
  get: () => selectedDeptUsers.value.map((user) => user.id),
  set: (ids) => {
    selectedDeptUsers.value = availableUsers.value.filter((user) =>
      ids.includes(user.id)
    )
  }
})
const validateMembers = () =>
  selectedDeptUsers.value.length > 0 || '请至少选择一位待添加成员'
const departmentSteps = [
  { title: '部门信息', description: '设置部门编码、上级和负责人' },
  { title: '联系与说明', description: '补充联系方式、排序及部门说明' }
]
const deptRules = {
  deptCode: [
    {
      required: true,
      whitespace: true,
      message: '请输入部门编码',
      trigger: 'blur'
    },
    { max: 50, message: '部门编码最多50个字符', trigger: 'blur' }
  ],
  deptName: [
    {
      required: true,
      whitespace: true,
      message: '请输入部门名称',
      trigger: 'blur'
    },
    { max: 100, message: '部门名称最多100个字符', trigger: 'blur' }
  ]
}
const validateDepartmentStep = async (step) => {
  if (step === 0) {
    const valid = await deptFormRef.value
      ?.validateField(['deptCode', 'deptName'])
      .catch(() => false)
    if (!valid) return false
    if (deptForm.value.active && !parentAvailable(deptForm.value))
      return '请先启用上级部门，或将当前部门设为停用'
    return true
  }
  if (
    deptForm.value.phone.length > 20 ||
    deptForm.value.address.length > 200 ||
    deptForm.value.description.length > 255
  )
    return '电话最多20字，地址最多200字，描述最多255字'
  return true
}
const departmentTreeForSelect = computed(() =>
  buildDepartmentTree(departments.value, deptForm.value.id)
)
const departmentAvailable = (department) =>
  departmentEnabled(department, departments.value)
const parentAvailable = (department) => {
  const parentId = department.parentId ?? department.parentDepartment?.id
  return (
    parentId == null ||
    departmentAvailable(departments.value.find((item) => item.id === parentId))
  )
}
const selectedDescendants = computed(
  () => descendantCount(departmentTree.value, selectedDepartmentId.value) || 0
)
const dependencyDialogVisible = ref(false)
const dependencyTitle = ref('删除前检查')
const dependencies = ref([])
const openDependency = (path) => {
  dependencyDialogVisible.value = false
  router.push(path)
}

watch([userDialogVisible, deptDialogVisible, deptUserDialogVisible], () => {
  managementError.value = ''
})
watch(userDialogVisible, (visible) => {
  if (!visible) clearPendingAvatar()
})

const fetchDetail = async (data) => {
  const token = detailRequests.next()
  const id = typeof data === 'object' ? data.id : data
  selectedDepartmentId.value = id
  selectedDepartment.value =
    departments.value.find((dept) => dept.id === id) || null
  departmentUsers.value = []
  statistics.value = {}
  detailLoading.value = true
  detailReady.value = false
  detailError.value = ''
  try {
    const [detail, members, counts] = await Promise.all([
      getDepartment(id),
      getDepartmentUsers(id),
      getDepartmentStatistics(id)
    ])
    if (
      !detailRequests.current(token) ||
      disposed ||
      selectedDepartmentId.value !== id
    )
      return
    selectedDepartment.value = detail.data
    departmentUsers.value = members.data || []
    statistics.value = counts.data || {}
    detailReady.value = true
  } catch (error) {
    if (detailRequests.current(token))
      detailError.value = errorText(error, '加载部门详情失败，请重试')
  } finally {
    if (detailRequests.current(token)) detailLoading.value = false
  }
}
const handleNodeClick = (data) => {
  if (writesDisabled.value) return
  return fetchDetail(data)
}
const refreshDirectory = async () => {
  const token = directoryRequests.next()
  detailRequests.invalidate()
  detailReady.value = false
  detailLoading.value = false
  directoryLoading.value = true
  usersError.value = ''
  try {
    const [userResult, departmentResult] = await Promise.all([
      getUsers(),
      getDepartments()
    ])
    if (!directoryRequests.current(token) || disposed) return
    users.value = userResult.data || []
    departments.value = departmentResult.data || []
    directoryReady.value = true
    if (
      selectedDepartmentId.value &&
      departments.value.some((dept) => dept.id === selectedDepartmentId.value)
    ) {
      await fetchDetail(selectedDepartmentId.value)
      if (detailError.value) throw new Error(detailError.value)
      await nextTick()
      treeRef.value?.setCurrentKey(selectedDepartmentId.value)
    } else {
      selectedDepartmentId.value = null
      selectedDepartment.value = null
      departmentUsers.value = []
      statistics.value = {}
    }
    await nextTick()
    treeRef.value?.filter(searchKeyword.value)
  } catch (error) {
    if (directoryRequests.current(token))
      usersError.value = errorText(error, '刷新失败，请重试')
    throw error
  } finally {
    if (directoryRequests.current(token)) directoryLoading.value = false
  }
}
const refreshSyncStatus = async (restartPolling = false) => {
  if (restartPolling) syncDeadline = Date.now() + 90000
  const token = syncRequests.next()
  syncLoading.value = true
  try {
    const result = await getDirectorySyncStatus()
    if (!syncRequests.current(token) || disposed) return
    syncDevices.value = result.data || []
    syncError.value = ''
    clearTimeout(syncTimer)
    if (
      Date.now() < syncDeadline &&
      syncDevices.value.some(
        (device) =>
          device.active && (device.needSync || device.authorizationDirty)
      )
    ) {
      syncTimer = setTimeout(() => refreshSyncStatus(), 3000)
    }
  } catch (error) {
    if (syncRequests.current(token))
      syncError.value = errorText(error, '加载门禁同步状态失败')
  } finally {
    if (syncRequests.current(token)) syncLoading.value = false
  }
}
const afterMutation = async () => {
  await refreshSyncStatus(true)
  try {
    await refreshDirectory()
  } catch {
    ElMessage.warning('修改已保存，但列表刷新失败，请点击刷新重试')
  }
}
const refreshDeptData = async () => {
  if (actionSaving.value || directoryLoading.value) return
  try {
    await refreshDirectory()
    await refreshSyncStatus(true)
    ElMessage.success('目录已刷新')
  } catch (error) {
    notifyError(error, '刷新失败')
  }
}
const loadUsers = refreshDeptData
const handleDeptSearch = (value) => treeRef.value?.filter(value)
const filterNode = (value, data) =>
  !value ||
  data.deptName.toLowerCase().includes(value.toLowerCase()) ||
  data.deptCode.toLowerCase().includes(value.toLowerCase())

const handlePreprovisionOidcUser = () => {
  if (writesDisabled.value) return
  clearPendingAvatar()
  userForm.value = blankUser('OIDC_PENDING')
  userDialogTitle.value = '预置统一认证用户'
  changePassword.value = false
  userDialogVisible.value = true
}
const handleCreateUser = () => {
  if (writesDisabled.value) return
  clearPendingAvatar()
  userForm.value = blankUser('LOCAL')
  userDialogTitle.value = '新建本地用户'
  changePassword.value = false
  userDialogVisible.value = true
}
const handleEditUser = (row) => {
  if (writesDisabled.value) return
  clearPendingAvatar()
  userForm.value = {
    ...blankUser(row.authProvider || 'LOCAL'),
    ...row,
    oucId: row.oucId || '',
    departmentIds: row.departments?.map((dept) => dept.id) || [],
    email: row.email || '',
    phone: row.phone || '',
    password: '',
    newPassword: '',
    confirmPassword: '',
    confirmNewPassword: ''
  }
  userDialogTitle.value = localAccount(row)
    ? '编辑本地用户'
    : pendingOidcAccount(row)
      ? '编辑预置统一认证用户'
      : '编辑统一认证用户'
  changePassword.value = false
  userDialogVisible.value = true
}
const handleSaveUser = guardAction(async () => {
  managementError.value = ''
  const invalid = [validateUserStep(0), validateUserStep(1)].find(
    (result) => result !== true
  )
  if (invalid) {
    managementError.value = invalid
    return
  }
  const form = userForm.value
  const pendingOidc = pendingOidcAccount(form)
  const ownIdentityChanged =
    isCurrentUser(form) &&
    (form.role !== authStore.state.user?.role ||
      changePassword.value ||
      form.username !== authStore.state.user?.username)
  if (ownIdentityChanged) {
    try {
      await ElMessageBox.confirm(
        '保存后当前账号需要重新登录。确定继续吗？',
        '登录身份变更',
        { type: 'warning' }
      )
    } catch {
      return
    }
  }
  const normalizedOucId = form.oucId?.trim() || null
  const departmentsPayload = form.departmentIds.map((id) => ({ id }))
  let savedResult = null
  const uploadedPendingPhoto = !form.id && !!pendingAvatarFile.value
  try {
    if (form.id) {
      const payload = {
        username: pendingOidc ? normalizedOucId : form.username.trim(),
        oucId: normalizedOucId,
        fullName: form.fullName.trim(),
        email: form.email.trim(),
        phone: form.phone.trim(),
        role: form.role,
        active: form.active,
        departments: departmentsPayload
      }
      if (editingLocal.value && changePassword.value)
        payload.password = form.newPassword
      savedResult = await updateUser(form.id, payload)
    } else if (pendingOidc) {
      savedResult = await preprovisionOidcUser({
        oucId: normalizedOucId,
        fullName: form.fullName.trim(),
        email: form.email.trim(),
        phone: form.phone.trim(),
        role: form.role,
        active: form.active,
        departments: departmentsPayload
      })
    } else {
      savedResult = await createUser({
        username: form.username.trim(),
        oucId: normalizedOucId,
        fullName: form.fullName.trim(),
        password: form.password,
        email: form.email.trim(),
        phone: form.phone.trim(),
        role: form.role,
        active: form.active,
        departments: departmentsPayload
      })
    }
  } catch (error) {
    managementError.value = errorText(error)
    notifyError(error)
    return
  }
  if (!form.id && pendingAvatarFile.value && savedResult?.data?.id) {
    try {
      const avatarResult = await uploadUserAvatar(
        savedResult.data.id,
        pendingAvatarFile.value
      )
      if (avatarResult?.data?.avatarUrl) {
        userForm.value.avatarUrl = avatarResult.data.avatarUrl
      }
      clearPendingAvatar()
    } catch (avatarError) {
      const created = savedResult.data
      clearPendingAvatar()
      userForm.value = {
        ...blankUser(created.authProvider || form.authProvider),
        ...created,
        oucId: created.oucId || normalizedOucId || '',
        departmentIds:
          created.departments?.map((dept) => dept.id) || form.departmentIds,
        email: created.email || '',
        phone: created.phone || ''
      }
      userDialogTitle.value = pendingOidcAccount(userForm.value)
        ? '编辑预置统一认证用户'
        : '编辑本地用户'
      managementError.value = `用户已创建，但照片上传失败：${errorText(avatarError, '请点击下方“上传头像”重试')}`
      ElMessage.warning('用户已创建，但照片上传失败，请重新上传')
      await afterMutation().catch(() => {})
      return
    }
  }
  clearPendingAvatar()
  userDialogVisible.value = false
  ElMessage.success(uploadedPendingPhoto ? '用户及照片已保存' : '用户已保存')
  if (isCurrentUser(form)) {
    await authStore.loadCurrentUser()
    if (!authStore.isAuthenticated.value) return
    if (!isSystemAdmin.value) {
      await router.replace('/')
      return
    }
  }
  await afterMutation()
})
const handleToggleUser = guardAction(async (row) => {
  if (isCurrentUser(row) || (row.active && lastAdministrator(row))) return
  const action = row.active ? '停用' : '启用'
  try {
    await ElMessageBox.confirm(
      `${action}用户“${row.fullName}”？${row.active ? '已有登录会话将失效，门禁撤权将在后台同步。历史记录和部门归属会保留。' : '账号恢复后，现有归属对应的门禁权限将在后台同步。'}`,
      `${action}用户`,
      { type: 'warning' }
    )
    await updateUserStatus(row.id, !row.active)
  } catch (error) {
    notifyError(error)
    return
  }
  ElMessage.success(`用户已${action}，门禁变更已排队`)
  await afterMutation()
})
const showDeletionCheck = async (kind, object) => {
  const result =
    kind === 'user'
      ? await getUserDeletionCheck(object.id)
      : await getDepartmentDeletionCheck(object.id)
  if (result.data.allowed) return true
  dependencyTitle.value = `暂时无法删除：${kind === 'user' ? object.fullName : object.deptName}`
  dependencies.value = result.data.dependencies || []
  dependencyDialogVisible.value = true
  return false
}
const handleDeleteUser = guardAction(async (row) => {
  if (isCurrentUser(row) || lastAdministrator(row)) return
  try {
    if (!(await showDeletionCheck('user', row))) return
    await ElMessageBox.confirm(
      `确定永久删除用户“${row.fullName}”（${row.username}）？如只需停止使用，请选择停用。`,
      '删除用户',
      { type: 'warning' }
    )
    await deleteUser(row.id)
  } catch (error) {
    notifyError(error)
    return
  }
  ElMessage.success('用户已删除')
  await afterMutation()
})
const beforeAvatarUpload = (rawFile) => {
  if (!validateAvatarFile(rawFile)) return false
  avatarUploading.value = true
  return true
}
const handleAvatarSuccess = async (response) => {
  avatarUploading.value = false
  if (response?.success && response.data) {
    if (response.data.id === userForm.value.id)
      userForm.value.avatarUrl = response.data.avatarUrl
    ElMessage.success('头像已立即保存')
    if (response.data.id === authStore.state.user?.id)
      await authStore.loadCurrentUser()
    await afterMutation()
  } else ElMessage.error(response?.message || '头像上传失败')
}
const handleAvatarError = () => {
  avatarUploading.value = false
  ElMessage.error('头像上传失败')
}

const handleAddDept = (parentId = null) => {
  if (writesDisabled.value) return
  deptForm.value = blankDepartment(parentId)
  deptDialogTitle.value = parentId == null ? '新建顶级部门' : '添加子部门'
  deptDialogVisible.value = true
}
const handleEditDept = guardAction(async (department) => {
  try {
    const result = await getDepartment(department.id)
    const dept = result.data
    if (!Object.hasOwn(dept, 'parentId'))
      throw new Error('部门详情缺少上级信息，请刷新后重试')
    deptForm.value = {
      ...blankDepartment(null),
      ...dept,
      parentId: dept.parentId,
      managerId: dept.manager?.id || null,
      description: dept.description || '',
      phone: dept.phone || '',
      address: dept.address || ''
    }
    deptDialogTitle.value = '编辑部门'
    deptDialogVisible.value = true
  } catch (error) {
    notifyError(error, '获取部门详情失败')
  }
})
const handleSaveDept = guardAction(async () => {
  managementError.value = ''
  if (!(await deptFormRef.value?.validate().catch(() => false))) return
  const form = deptForm.value
  const before = departments.value.find((dept) => dept.id === form.id)
  if (before?.active && !form.active) {
    try {
      await ElMessageBox.confirm(
        `停用“${before.deptName}”及其 ${descendantCount(departmentTree.value, before.id) || 0} 个子部门？该分支授予的门禁权限会撤销，其他授权来源会保留。`,
        '停用部门分支',
        { type: 'warning' }
      )
    } catch {
      return
    }
  }
  const payload = {
    deptCode: form.deptCode.trim(),
    deptName: form.deptName.trim(),
    description: form.description.trim(),
    sortOrder: form.sortOrder,
    phone: form.phone.trim(),
    address: form.address.trim(),
    active: form.active,
    parentId: form.parentId ?? null,
    managerId: form.managerId ?? null
  }
  let saved
  try {
    saved = form.id
      ? await updateDepartment(form.id, payload)
      : await createDepartment(payload)
  } catch (error) {
    managementError.value = errorText(error)
    notifyError(error)
    return
  }
  selectedDepartmentId.value = saved.data.id
  deptDialogVisible.value = false
  ElMessage.success('部门已保存，相关门禁变更已排队')
  await afterMutation()
})
const handleToggleDeptStatus = guardAction(async (dept) => {
  const action = dept.active ? '停用' : '启用'
  const count = descendantCount(departmentTree.value, dept.id) || 0
  const detail = dept.active
    ? `同时停用全部 ${count} 个子部门，并撤销该分支授予的门禁权限；其他授权来源保留。`
    : '只恢复当前部门，子部门需逐个明确启用。'
  try {
    await ElMessageBox.confirm(
      `确定${action}“${dept.deptName}”？${detail}`,
      `${action}部门`,
      { type: 'warning' }
    )
    await updateDepartmentStatus(dept.id, !dept.active)
  } catch (error) {
    notifyError(error)
    return
  }
  ElMessage.success(`部门已${action}，门禁变更已排队`)
  await afterMutation()
})
const handleDeleteDept = guardAction(async (dept) => {
  try {
    if (!(await showDeletionCheck('department', dept))) return
    await ElMessageBox.confirm(
      `确定永久删除部门“${dept.fullPath || dept.deptName}”？此操作不可恢复。`,
      '删除部门',
      { type: 'warning' }
    )
    await deleteDepartment(dept.id)
  } catch (error) {
    notifyError(error)
    return
  }
  ElMessage.success('部门已删除')
  await afterMutation()
})
const handleAddDeptUsers = () => {
  if (
    writesDisabled.value ||
    !detailReady.value ||
    !departmentAvailable(selectedDepartment.value)
  )
    return
  selectedDeptUsers.value = []
  memberDepartmentId.value = selectedDepartmentId.value
  deptUserDialogVisible.value = true
}
const handleAddSelectedDeptUsers = guardAction(async () => {
  managementError.value = ''
  if (!selectedDeptUsers.value.length) {
    managementError.value = '请选择待添加成员'
    return
  }
  const id = memberDepartmentId.value
  if (id !== selectedDepartmentId.value) {
    managementError.value = '当前部门已变化，请重新选择'
    return
  }
  let result
  try {
    result = await moveUsersToDepartment(
      id,
      selectedDeptUsers.value.map((user) => user.id)
    )
  } catch (error) {
    managementError.value = errorText(error)
    notifyError(error)
    return
  }
  deptUserDialogVisible.value = false
  ElMessage.success(`已添加 ${result.data.changed} 位成员，其他部门归属已保留`)
  await afterMutation()
})
const handleRemoveDeptUser = guardAction(async (user) => {
  const id = selectedDepartmentId.value
  if (!detailReady.value) return
  try {
    const managerNote =
      selectedDepartment.value.manager?.id === user.id
        ? '该用户仍是部门负责人；如需更换，请编辑部门负责人。'
        : ''
    await ElMessageBox.confirm(
      `将“${user.fullName}”从“${selectedDepartment.value.deptName}”移除？其他部门归属保留，相关门禁权限会重新计算。${managerNote}`,
      '从本部门移除',
      { type: 'warning' }
    )
    await removeUsersFromDepartment(id, [user.id])
  } catch (error) {
    notifyError(error)
    return
  }
  ElMessage.success('已从本部门移除，其他归属已保留')
  await afterMutation()
})
const getRoleText = (role) =>
  ({
    SYSTEM_ADMIN: '系统管理员',
    RESERVATION_MANAGER: '预约与使用管理员',
    RESERVATION_USER: '预约使用用户'
  })[role] || role
const getRoleLabel = getRoleText
const getRoleType = (role) =>
  ({
    SYSTEM_ADMIN: 'danger',
    RESERVATION_MANAGER: 'warning',
    RESERVATION_USER: 'info'
  })[role] || 'info'
const formatDate = formatDateTime

onMounted(async () => {
  if (!isSystemAdmin.value) {
    await router.replace('/')
    return
  }
  try {
    await refreshDirectory()
  } catch {
    /* inline error keeps editing disabled until a complete directory is loaded */
  }
  await refreshSyncStatus(true)
})
onUnmounted(() => {
  disposed = true
  clearPendingAvatar()
  directoryRequests.invalidate()
  detailRequests.invalidate()
  syncRequests.invalidate()
  clearTimeout(syncTimer)
})
</script>

<style scoped>
.directory-mobile-cards {
  display: none;
}
.directory-person-card {
  padding: 14px 0;
  border-bottom: 1px solid #e4e7ed;
}
.directory-person-heading {
  display: flex;
  align-items: center;
  gap: 10px;
}
.directory-person-heading > div {
  min-width: 0;
  flex: 1;
}
.directory-person-heading small {
  display: block;
  color: #606266;
  font-size: 12px;
  margin-top: 4px;
  overflow-wrap: anywhere;
}
.directory-person-departments {
  font-size: 13px;
  line-height: 1.6;
  margin: 8px 0;
  overflow-wrap: anywhere;
}
.directory-person-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
}
.directory-person-actions .el-button {
  margin: 0;
}
.directory-sync-card {
  margin-bottom: 16px;
  flex-shrink: 0;
}
.directory-sync-header,
.directory-sync-items {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}
.directory-sync-header strong {
  margin-right: auto;
}
.directory-note {
  display: block;
  color: #606266;
  font-size: 12px;
  line-height: 1.6;
  margin: 8px 0;
}
.dependency-row {
  display: flex;
  align-items: center;
  gap: 16px;
  justify-content: space-between;
  padding: 12px 0;
  border-bottom: 1px solid #e4e7ed;
}
.dependency-row p {
  margin: 6px 0 0;
  color: #606266;
}
.user-department-management {
  padding: 20px;
  min-height: 100%;
  display: flex;
  flex-direction: column;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.header-user-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.avatar-upload-row {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.header-card {
  margin-bottom: 20px;
}

.header-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-wrapper h3 {
  margin: 0;
}

.main-content {
  flex: 1;
  display: flex;
  gap: 20px;
  min-height: 0;
}

.tree-card {
  width: 320px;
  flex: 0 0 320px;
  align-self: flex-start;
  display: flex;
  flex-direction: column;
}

.tree-card :deep(.el-card__body) {
  flex: 1;
  overflow-y: auto;
}

.tree-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
}

.search-input {
  width: 200px;
}

.custom-tree-node {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 14px;
  padding-right: 8px;
}

.node-label {
  display: flex;
  align-items: center;
  gap: 5px;
}

.node-actions {
  display: flex;
  gap: 5px;
}

.detail-card {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.detail-card :deep(.el-card__body) {
  flex: 1;
  overflow-y: auto;
}

.empty-state {
  display: flex;
  align-items: center;
  justify-content: center;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.detail-header h3 {
  margin: 0;
}

.info-section {
  margin-bottom: 30px;
}

.stats-section {
  margin: 30px 0;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 4px;
}

.stats-section h4 {
  margin-top: 0;
  margin-bottom: 20px;
}

.members-section {
  margin-top: 30px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.section-header h4 {
  margin: 0;
}

:deep(.el-tabs__content) {
  overflow: visible;
}

@media screen and (max-width: 768px) {
  .directory-mobile-cards {
    display: block;
  }
  .directory-desktop-table {
    display: none;
  }
  .main-content {
    flex-direction: column;
  }

  .tree-card {
    width: 100%;
    flex-basis: auto;
    max-height: 300px;
    margin-bottom: 0;
  }

  .detail-card {
    width: 100%;
  }

  .user-department-management {
    padding: 8px;
  }
  .tree-header {
    align-items: flex-start;
    flex-wrap: wrap;
  }
  .search-input {
    width: 100%;
  }
  .dependency-row {
    align-items: flex-start;
  }

  .header-wrapper {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .header-actions {
    width: 100%;
    display: flex;
    justify-content: flex-start;
  }

  .detail-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .detail-actions {
    width: 100%;
    display: flex;
    flex-wrap: wrap;
    gap: 5px;
  }
}
</style>
