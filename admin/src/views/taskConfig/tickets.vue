<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">任务管理</span>
			<h2 class="nf-page-hero__title">门票记录</h2>
			<p class="nf-page-hero__desc">查看用户门票增减明细，支持按标题、类型、用户昵称、手机号及时间范围筛选查询</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
				<el-form-item label="标题">
					<el-input class="nf-filter-input" @keydown.enter.native="select" placeholder="请输入标题"
						v-model="sendUserName"></el-input>
				</el-form-item>
				<el-form-item label="类型">
					<el-select v-model="sendPhone" class="nf-filter-select" @change="select()">
						<el-option v-for="item in statesnum" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="用户昵称">
					<el-input class="nf-filter-input" @keydown.enter.native="select" placeholder="请输入用户昵称"
						v-model="userName"></el-input>
				</el-form-item>
				<el-form-item label="用户手机号">
					<el-input class="nf-filter-input" @keydown.enter.native="select" placeholder="请输入接收用户手机号"
						v-model="phone"></el-input>
				</el-form-item>
				<el-form-item label="开始时间">
					<el-date-picker class="nf-filter-date" v-model="startTime" align="right" type="date"
						format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间" @change="select">
					</el-date-picker>
				</el-form-item>
				<el-form-item label="结束时间">
					<el-date-picker class="nf-filter-date" v-model="endTime" align="right" type="date"
						format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择结束时间" @change="select">
					</el-date-picker>
				</el-form-item>
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-search" @click="select">查询</el-button>
					<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans">重置</el-button>
				</el-form-item>
			</el-form>
		</div>

		<div class="nf-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData.list">
				<el-table-column prop="id" label="编号" width="80">
					<template slot-scope="scope">
						{{scope.$index+1}}
					</template>
				</el-table-column>
				<el-table-column prop="id" label="编号" width="160">
				</el-table-column>
				<el-table-column prop="userName" label="用户昵称">
					<template slot-scope="scope">
						<span class="nf-text-accent nf-link" @click="updates(scope.row.userId)">
							{{ scope.row.userName ? scope.row.userName : '未绑定' }}
						</span>
					</template>
				</el-table-column>
				<el-table-column prop="phone" label="用户手机号">
				</el-table-column>
				<el-table-column prop="recordTitle" label="标题">
				</el-table-column>
				<el-table-column prop="recordType" label="类型">
					<template slot-scope="scope">
						<span v-if="scope.row.recordType==1">签到获得</span>
						<span v-if="scope.row.recordType==2">每日任务获得</span>
						<span v-if="scope.row.recordType==3">赠送门票</span>
						<span v-if="scope.row.recordType==4">门票转赠</span>
						<span v-if="scope.row.recordType==5">管理端修改</span>
						<span v-if="scope.row.recordType==6">观看广告</span>
						<span v-if="scope.row.recordType==7">门票转金币</span>
					</template>
				</el-table-column>
				<el-table-column prop="ticketsNum" label="门票数量">
					<template slot-scope="scope">
						<span v-if="scope.row.operateType==1" class="nf-text-accent"> + {{scope.row.ticketsNum}}</span>
						<span v-if="scope.row.operateType==2" class="nf-text-danger"> - {{scope.row.ticketsNum}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="recordContent" label="描述内容">
				</el-table-column>
				<el-table-column prop="createTime" label="创建时间">
				</el-table-column>
			</el-table>
			<div class="nf-pagination-wrap">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
					layout="total,sizes, prev, pager, next,jumper" :total="tableData.total">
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
				giftName:'',
        startTime:'',
        endTime:'',
        statesnum: [{
        		value: '',
        		label: '全部'
        	},
        	{
        		value: 1,
        		label: '签到获得'
        	}, {
        		value: 2,
        		label: '每日任务获得'
        	}, {
        		value: 3,
        		label: '赠送门票'
        	},
          {
          	value: 4,
          	label: '门票转赠'
          }, {
          	value: 5,
          	label: '管理端修改'
          }, {
          	value: 6,
          	label: '观看广告'
          }, {
          	value:7,
          	label: '门票转金币'
          }
        ],
			}
		},
		methods: {
			// 获取数据列表
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('usertickets/allTicketsRecord'),
					method: 'post',
					data: this.$http.adornData({
						'pageNum': this.page,
						'pageSize': this.limit,
						'userName': this.userName,
						'phone': this.phone,
						'title': this.sendUserName,
						'recordeType': this.sendPhone,
						'operateType':'',
            'startTime':this.startTime,
            'endTime':this.endTime,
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
        this.startTime = ''
        this.endTime = ''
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
		width: 200px;
	}

	.nf-filter-select {
		width: 150px;
	}

	.nf-filter-date {
		width: 160px;
	}

	.nf-filter-actions .el-button + .el-button {
		margin-left: 8px !important;
		margin-top: 0 !important;
	}

	.nf-pagination-wrap {
		text-align: center;
		margin-top: 12px;
		padding-top: 12px;
		border-top: 1px solid var(--nf-border, #E8EAED);
	}

	.nf-text-accent {
		color: var(--nf-brand, #ff56b6);
	}

	.nf-link {
		cursor: pointer;
	}

	.nf-text-danger {
		color: #ff4949;
	}
</style>
