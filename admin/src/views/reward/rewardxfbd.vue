<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">打赏管理</span>
			<h2 class="nf-page-hero__title">消费榜单</h2>
			<p class="nf-page-hero__desc">查看用户礼物消费排行榜，支持按日榜/月榜筛选，按用户昵称与手机号查询榜单用户及礼物金额</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
				<el-form-item label="筛选">
					<el-select v-model="type" class="nf-filter-input" @change="selectsx()">
						<el-option v-for="item in platforms" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="用户昵称">
					<el-input class="nf-filter-input" @keydown.enter.native="select" placeholder="请输入用户昵称"
						v-model="userName" clearable>
					</el-input>
				</el-form-item>
				<el-form-item label="手机号">
					<el-input class="nf-filter-input" @keydown.enter.native="select" placeholder="请输入手机号"
						v-model="phone" clearable>
					</el-input>
				</el-form-item>
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-search" @click="select">查询</el-button>
					<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans">重置</el-button>
				</el-form-item>
			</el-form>
		</div>

		<div class="nf-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData.list">
				<el-table-column fixed prop="userId" label="编号" width="50">
				</el-table-column>
				<el-table-column prop="avatar" label="头像">
					<template slot-scope="scope">
						<img :src="scope.row.avatar" alt="" class="nf-table-avatar" />
					</template>
				</el-table-column>
				<el-table-column fixed prop="sendUserName" label="用户">
					<template slot-scope="scope">
						<span class="nf-link-name" @click="updates(scope.row.userId)">
							{{ scope.row.userName ? scope.row.userName : '未绑定' }}
						</span>
					</template>
				</el-table-column>
				<el-table-column prop="sex" label="性别">
					<template slot-scope="scope">
						<span v-if="scope.row.sex==1">男</span>
						<span v-else-if="scope.row.sex==2">女</span>
						<span v-else>未设置</span>
					</template>
				</el-table-column>
				<el-table-column prop="phone" label="手机号">
				</el-table-column>
				<el-table-column prop="money" label="礼物金额">
				</el-table-column>
			</el-table>
			<div class="nf-pagination-wrap">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
					layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
				</el-pagination>
			</div>
		</div>
	</div>
</template>

<script>
	export default {
		data() {
			return {
				page: 1,
				limit: 10,
				tableDataLoading: true,
				dialogFormVisible: false,
				tableData: {},
				memberName: '',
				memberImg: '',
				memberId: '',
				sort: '',
				title: '添加',
				userName: '',
				phone: '',
				sendUserName: '',
				sendPhone: '',
				giftName: '',
				type: '',
				platforms: [{
					value: '',
					label: '全部'
				}, {
					value: '1',
					label: '日榜'
				}, {
					value: '2',
					label: '月榜'
				}],
			}
		},
		methods: {
			// 查询
			selectsx() {
				this.page = 1
				this.dataSelect()
			},
			// 获取数据列表
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('/gift/selectConsumptionList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'userName': this.userName,
						'phone': this.phone,
						'type': this.type,

					})
				}).then(({
					data
				}) => {
					if (data && data.code === 0) {
						console.log('消费列表', data)
						this.tableDataLoading = false
						let returnData = data.data;
						this.tableData = returnData;
					}

				})
			},

			handleCurrentChange(val) {
				this.page = val
				this.dataSelect()
			},
			handleSizeChange(val) {
				this.limit = val
				this.dataSelect()
			},
			// 查询
			select() {
				this.page = 1
				this.dataSelect()
			},
			// 重置
			cleans() {
				this.type = ''
				this.phone = ''
				this.userName = ''
				this.sendUserName = ''
				this.sendPhone = ''
				this.giftName = ''
				this.dataSelect()
			},
			// 详情跳转
			updates(userId) {
				if (userId) {
					this.$router.push({
						path: '/userDetail',
						query: {
							userId: userId
						}
					})
				}

			},
		},
		mounted() {
			this.dataSelect()
		}
	}
</script>

<style scoped="scoped">
	.nf-list-page {
		min-width: 0;
	}

	.nf-filter-input {
		width: 150px;
	}

	.nf-filter-actions .el-button + .el-button {
		margin-left: 8px !important;
		margin-top: 0 !important;
	}

	.nf-table-avatar {
		width: 60px;
		height: 60px;
		object-fit: cover;
		border-radius: 6px;
		vertical-align: middle;
	}

	.nf-link-name {
		color: var(--nf-brand, #ff56b6);
		cursor: pointer;
	}

	.nf-link-name:hover {
		color: var(--nf-brand-deep, #ff23a0);
	}

	.nf-pagination-wrap {
		text-align: center;
		margin-top: 12px;
		padding-top: 12px;
		border-top: 1px solid var(--nf-border, #E8EAED);
	}
</style>
