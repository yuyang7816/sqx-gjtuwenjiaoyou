<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">日志管理</span>
			<h2 class="nf-page-hero__title">搜索词记录</h2>
			<p class="nf-page-hero__desc">查看用户搜索词历史记录，支持按搜索用户、电话、搜索内容与时间范围筛选</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
				<el-form-item label="搜索用户">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入搜索用户"
						v-model="sysUserName"></el-input>
				</el-form-item>
				<el-form-item label="用户电话">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入用户电话"
						v-model="projectName"></el-input>
				</el-form-item>
				<el-form-item label="搜索内容">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入搜索内容"
						v-model="projectRemark"></el-input>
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
				<el-table-column prop="searchId" label="编号" width="80">
				</el-table-column>
				<el-table-column prop="userName" label="搜索用户" width="130">
					<template slot-scope="scope">
						<span class="nf-link-name" @click="updates(scope.row)">
							{{ scope.row.userName ? scope.row.userName : '未绑定' }}
						</span>
					</template>
				</el-table-column>
				<el-table-column prop="phone" label="用户电话 " width="160">
				</el-table-column>
				<el-table-column prop="searchName" label="搜索内容 ">
				</el-table-column>
				<el-table-column prop="num" label="搜索次数 " width="80">
				</el-table-column>
				<el-table-column prop="updateTime" label="搜索时间" width="160">
				</el-table-column>
			</el-table>
			<div class="nf-pagination-wrap">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 15, 20, 25]" :page-size="limit" :current-page="page"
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
				limit: 10,
				page: 1,
				integralName: '',
				describes: '',
				integralNum: '',

				tableDataLoading: true,
				tableData: [],
				projectName: '',
				projectRemark: '',
				info: '',
				sysUserName: '',
				startTime: '',
				endTime: '',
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
					{
						label: '账号已锁定',
						value: 2
					},
				],
			}
		},
		methods: {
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
			// 详情跳转
			updates(row) {
				this.$router.push({
					path: '/userDetail',
					query: {
						userId: row.userId
					}
				})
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
				this.dataSelect()
			},

			// 获取数据列表
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('search/selectSearchList'),
					method: 'get',
					// data: this.$http.adornData({
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'searchName': this.projectRemark,
						'userId': '',
						'userName': this.sysUserName,
						'phone': this.projectName,
						'startTime': this.startTime,
						'endTime': this.endTime,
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
			// this.startTime = this.infos.stockDate
			// this.endTime = this.infos.stockDate
			this.dataSelect()
		}
	}
</script>

<style scoped="scoped">
	.nf-list-page {
		min-width: 0;
	}

	.nf-filter-input {
		width: 180px;
	}

	.nf-filter-date {
		width: 200px;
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
</style>
