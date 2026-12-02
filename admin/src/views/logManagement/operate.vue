<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">日志管理</span>
			<h2 class="nf-page-hero__title">操作日志</h2>
			<p class="nf-page-hero__desc">查看管理员与用户的操作记录，支持按状态、用户昵称与用户类型筛选</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
				<el-form-item label="状态">
					<el-select v-model="info" class="nf-filter-select" @change="select()">
						<el-option v-for="item in statesnum" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="用户昵称">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入用户昵称"
						v-model="sysUserName"></el-input>
				</el-form-item>
				<el-form-item label="用户类型">
					<el-select v-model="userType" class="nf-filter-select" @change="select()">
						<el-option v-for="item in usernum" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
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
				</el-table-column>
				<el-table-column prop="userType" label="用户类型" width="100">
					<template slot-scope="scope">
						<div v-if="scope.row.userType==1">管理员</div>
						<div v-if="scope.row.userType==2">用户</div>
					</template>
				</el-table-column>
				<el-table-column prop="creatorName" label="操作管理员" width="130">
				</el-table-column>
				<el-table-column prop="userName" label="用户昵称" width="120">
					<template slot-scope="scope">
						<span class="nf-link-name" @click="updates(scope.row.userId)">{{ scope.row.userName?scope.row.userName:'-' }}</span>
					</template>
				</el-table-column>
				<el-table-column prop="operation" label="用户操作" width="100">
				</el-table-column>
				<el-table-column prop="request_uri" label="请求URL" width="200">
					<template slot-scope="scope">
						<el-popover placement="top-start" title="" trigger="hover">
							<div class="nf-cell-clamp" slot="reference">{{scope.row.request_uri}}</div>
							<div class="nf-popover-body">{{scope.row.request_uri}}</div>
						</el-popover>
					</template>
				</el-table-column>
				<el-table-column prop="request_method" label="请求方式" width="130">
				</el-table-column>
				<el-table-column prop="requestParams" label="请求参数" width="200">
					<template slot-scope="scope">
						<el-popover placement="top-start" title="" trigger="hover">
							<div class="nf-cell-clamp" slot="reference">{{scope.row.requestParams}}</div>
							<div class="nf-popover-body">{{scope.row.requestParams}}</div>
						</el-popover>
					</template>
				</el-table-column>
				<el-table-column prop="requestTime" label="请求时长" width="80">
					<template slot-scope="scope">
						<div>{{scope.row.requestTime}}ms</div>
					</template>
				</el-table-column>
				<el-table-column prop="ip" label="操作IP " width="160">
				</el-table-column>
				<el-table-column prop="userAgent" label="用户代理">
					<template slot-scope="scope">
						<el-popover placement="top-start" title="" trigger="hover">
							<div class="nf-cell-clamp" slot="reference">{{scope.row.userAgent}}</div>
							<div class="nf-popover-body">{{scope.row.userAgent}}</div>
						</el-popover>
					</template>
				</el-table-column>
				<el-table-column prop="createTime" label="操作时间" width="160">
				</el-table-column>
				<el-table-column prop="status" label="状态" width="100">
					<template slot-scope="scope">
						<span class="nf-text-success" v-if="scope.row.status==1">操作成功</span>
						<span class="nf-text-danger" v-else>失败</span>
					</template>
				</el-table-column>
			</el-table>
			<div class="nf-pagination-wrap">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 15, 20, 25]" :page-size="limit" :current-page="page"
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
				limit: 10,
				page: 1,
				integralName: '',
				describes: '',
				integralNum: '',

				tableDataLoading: true,
				tableData: [],
				projectName:'',
				projectRemark:'',
				info:'',
				sysUserName:'',
				startTime:'',
				endTime:'',
				infos: {
				  stockDate: this.getNowTime(), //日期
				},
        statesnum: [{
        		label: '全部',
        		value: ''
        	},
        	{
        		label: '操作成功',
        		value: 1
        	},
        	{
        		label: '失败',
        		value: 0
        	},

        ],
        userType:'',
        usernum: [{
        		label: '全部',
        		value: ''
        	},
        	{
        		label: '管理员',
        		value: 1
        	},
        	{
        		label: '用户',
        		value: 2
        	},

        ],
			}
		},
		methods: {
      // 详情跳转
      updates(userId) {
        this.$router.push({
          path: '/userDetail',
          query: {
            userId: userId
          }
        })
      },
			//处理默认选中当前日期
			getNowTime() {
			  var now = new Date();
			  var year = now.getFullYear(); //得到年份
			  var month = now.getMonth(); //得到月份
			  var date = now.getDate(); //得到日期
			  var hh = now.getHours() < 10 ? "0" + now.getHours() : now.getHours();
			  var mm = now.getMinutes() < 10 ? "0" + now.getMinutes() : now.getMinutes();
			  var ss = now.getSeconds() < 10 ? "0" + now.getSeconds() : now.getSeconds();
			  month = month + 1;
			  month = month.toString().padStart(2, "0");
			  date = date.toString().padStart(2, "0");
			  var defaultDate = `${year}-${month}-${date}`;
			  return defaultDate;
			  this.$set(this.info, "stockDate", defaultDate);
			},

			handleSizeChange(val) {
				this.limit = val
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val
				this.dataSelect()
			},
			// 查询
			select() {
				this.page = 1
				this.dataSelect()
			},
			// 重置
			cleans() {
				this.page = 1
				this.projectName = ''
				this.projectRemark = ''
				this.info = ''
				this.sysUserName = ''
				this.startTime = ''
				this.endTime = ''
				this.integralName = ''
        this.userType = ''
				this.dataSelect()
			},

			// 获取数据列表
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('sys/log/operation/page'),
					method: 'post',
					data: this.$http.adornData({
						'pageNum': this.page,
						'pageSize': this.limit,
						'order': '',
						'orderField':'',
            'userName':this.sysUserName,
						'creatorName':'',
						'status':this.info,
            'userType':this.userType,
            '_t':'',
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.tableData = returnData
				})
			}
		},
		mounted() {
			this.startTime = this.infos.stockDate
			this.endTime = this.infos.stockDate
			this.dataSelect()
		}
	}
</script>

<style scoped="scoped">
	.nf-list-page {
		min-width: 0;
	}

	.nf-filter-select {
		width: 150px;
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

	.nf-link-name {
		color: var(--nf-brand, #ff56b6);
		cursor: pointer;
	}

	.nf-link-name:hover {
		color: var(--nf-brand-deep, #ff23a0);
	}

	.nf-text-success {
		color: #13ce66;
	}

	.nf-text-danger {
		color: #ff4949;
	}

	.nf-cell-clamp {
		display: -webkit-box;
		-webkit-box-orient: vertical;
		-webkit-line-clamp: 3;
		overflow: hidden;
		max-height: 80px;
	}

	.nf-popover-body {
		width: 300px;
		word-break: break-all;
	}
</style>
