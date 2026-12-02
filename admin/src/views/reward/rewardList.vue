<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">打赏管理</span>
			<h2 class="nf-page-hero__title">打赏记录</h2>
			<p class="nf-page-hero__desc">查看用户打赏礼物记录，支持按赠送用户、接收用户、手机号及礼物名称筛选，查看佣金分配与平台金额明细</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
				<el-form-item label="赠送用户">
					<el-input class="nf-filter-input" @keydown.enter.native="select" placeholder="请输入赠送用户"
						v-model="sendUserName" clearable>
					</el-input>
				</el-form-item>
				<el-form-item label="赠送用户手机号">
					<el-input class="nf-filter-input" @keydown.enter.native="select" placeholder="请输入赠送用户手机号"
						v-model="sendPhone" clearable>
					</el-input>
				</el-form-item>
				<el-form-item label="接收用户">
					<el-input class="nf-filter-input" @keydown.enter.native="select" placeholder="请输入接收用户"
						v-model="userName" clearable>
					</el-input>
				</el-form-item>
				<el-form-item label="接收用户手机号">
					<el-input class="nf-filter-input" @keydown.enter.native="select" placeholder="请输入接收用户手机号"
						v-model="phone" clearable>
					</el-input>
				</el-form-item>
				<el-form-item label="礼物名称">
					<el-input class="nf-filter-input" @keydown.enter.native="select" placeholder="请输入礼物名称"
						v-model="giftName" clearable></el-input>
				</el-form-item>
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-search" @click="select">查询</el-button>
					<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans">重置</el-button>
				</el-form-item>
			</el-form>
		</div>

		<div class="nf-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData.list">
				<el-table-column fixed prop="giftId" label="编号" width="50">
				</el-table-column>
				<el-table-column fixed prop="sendUserName" label="赠送用户">
					<template slot-scope="scope">
						<span class="nf-link-name" @click="updates(scope.row.sendUserId)">
							{{ scope.row.sendUserName ? scope.row.sendUserName : '未绑定' }}
						</span>
					</template>
				</el-table-column>
				<el-table-column prop="sendPhone" label="赠送用户手机号">
				</el-table-column>
				<el-table-column fixed prop="userName" label="接收用户">
					<template slot-scope="scope">
						<span class="nf-link-name" @click="updates(scope.row.userId)">
							{{ scope.row.userName ? scope.row.userName : '未绑定' }}
						</span>
					</template>
				</el-table-column>
				<el-table-column prop="phone" label="接收用户手机号">
				</el-table-column>
				<el-table-column prop="giftImg" label="图片" width="100">
					<template slot-scope="scope">
						<img :src="scope.row.giftImg" alt="" class="nf-table-avatar" />
					</template>
				</el-table-column>
				<el-table-column prop="giftName" label="名称">
				</el-table-column>
				<el-table-column prop="giftMoney" label="礼物金币数">
				</el-table-column>
				<el-table-column prop="userMoney" label="用户佣金">
					<template slot-scope="scope">
						<span>{{scope.row.userMoney?scope.row.userMoney:'0'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="firstIncome" label="一级佣金">
					<template slot-scope="scope">
						<span class="nf-text-danger">
							{{scope.row.firstIncome ? scope.row.firstIncome : '0'}}
						</span>
					</template>
				</el-table-column>
				<el-table-column prop="firstUserName" label="一级用户">
					<template slot-scope="scope">
						<span class="nf-link-name" @click="updates(scope.row.firstUserId)">
							{{scope.row.firstUserName ? scope.row.firstUserName : '未绑定'}}
						</span>
					</template>
				</el-table-column>
				<el-table-column prop="secondIncome" label="二级佣金">
					<template slot-scope="scope">
						<span class="nf-text-danger">
							{{scope.row.secondIncome ? scope.row.secondIncome : '0'}}
						</span>
					</template>
				</el-table-column>
				<el-table-column prop="secondUserName" label="二级用户">
					<template slot-scope="scope">
						<span class="nf-link-name" @click="updates(scope.row.secondUserId)">
							{{scope.row.secondUserName ? scope.row.secondUserName : '未绑定'}}
						</span>
					</template>
				</el-table-column>
				<el-table-column prop="pingMoney" label="平台金额">
					<template slot-scope="scope">
						<span>{{scope.row.pingMoney?scope.row.pingMoney:'0'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="createTime" label="创建时间">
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
				userName:'',
				phone:'',
				sendUserName:'',
				sendPhone:'',
				giftName:''
			}
		},
		methods: {
			// 获取数据列表
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('gift/selectGiftUser'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'userName': this.userName,
						'phone': this.phone,
						'sendUserName': this.sendUserName,
						'sendPhone': this.sendPhone,
						'giftName':this.giftName
					})
				}).then(({
					data
				}) => {
					if (data && data.code === 0) {
						console.log('会员列表', data)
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
				this.phone = ''
				this.userName = ''
				this.sendUserName = ''
				this.sendPhone = ''
				this.giftName = ''
				this.dataSelect()
			},
			// 详情跳转
			updates(userId) {
        if(userId){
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

	.nf-text-danger {
		color: #DD0000;
	}

	.nf-pagination-wrap {
		text-align: center;
		margin-top: 12px;
		padding-top: 12px;
		border-top: 1px solid var(--nf-border, #E8EAED);
	}
</style>
