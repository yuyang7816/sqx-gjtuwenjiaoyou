<template>
	<div class="nf-dc-page">
		<div class="nf-page-hero">
			<a href="#" class="nf-back-link" @click.prevent="prev">
				<icon-svg name="jiantou" class="nf-back-link__icon"></icon-svg>
				返回
			</a>
			<span class="nf-page-hero__badge">公会管理</span>
			<h2 class="nf-page-hero__title">公会收益统计</h2>
			<p class="nf-page-hero__desc">查看公会总收益、订单与礼物收益汇总，支持按天/月/年维度筛选，并查看成员收益明细</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-date"></i>
				<span>时间筛选</span>
			</div>
			<el-form :inline="true" class="nf-filter-form">
				<el-form-item label="查询维度">
					<el-select v-model="flag" class="nf-dc-select" @change="orderfenxi">
						<el-option v-for="item in flags" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="开始时间">
					<el-date-picker class="nf-dc-date" v-model="info.stockDate" align="right" type="date"
						format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间" @change="animeOrder">
					</el-date-picker>
				</el-form-item>
			</el-form>
		</div>

		<div class="nf-kpi-section" v-loading="tableDataLoading">
			<div class="nf-kpi-grid">
				<div class="nf-kpi-card">
					<div class="nf-kpi-card__label">总收益</div>
					<div class="nf-kpi-card__value">
						<span>{{ taskStat.sumMoney ? taskStat.sumMoney : 0 }}</span>
						<span class="nf-kpi-card__unit">元</span>
					</div>
				</div>
				<div class="nf-kpi-card">
					<div class="nf-kpi-card__label">订单收益</div>
					<div class="nf-kpi-card__value">
						<span>{{ taskStat.ordersMoney ? taskStat.ordersMoney : 0 }}</span>
						<span class="nf-kpi-card__unit">元</span>
					</div>
				</div>
				<div class="nf-kpi-card">
					<div class="nf-kpi-card__label">礼物收益</div>
					<div class="nf-kpi-card__value">
						<span>{{ taskStat.giftMoney ? taskStat.giftMoney : 0 }}</span>
						<span class="nf-kpi-card__unit">元</span>
					</div>
				</div>
			</div>
		</div>

		<div class="nf-table-card">
			<div class="nf-table-card__head">
				<i class="el-icon-s-data"></i>
				<span>成员收益明细</span>
			</div>
			<el-table v-loading="tableDataLoading" :data="tableData2.records">
				<el-table-column prop="userId" label="编号" width="80">
				</el-table-column>
				<el-table-column prop="userName" label="用户名称" width="120">
					<template slot-scope="scope">
						<span class="nf-text-accent nf-text-link" @click="updates(scope.row)">
							{{ scope.row.userName ? scope.row.userName : '未绑定' }}
						</span>
					</template>
				</el-table-column>
				<el-table-column prop="avatar" label="用户头像" width="100">
					<template slot-scope="scope">
						<img v-if="scope.row.avatar && scope.row.avatar != ''" :src="scope.row.avatar"
							class="nf-table-thumb" alt="" />
						<span v-else class="nf-text-muted">暂无图片</span>
					</template>
				</el-table-column>
				<el-table-column prop="money" label="收益">
				</el-table-column>
				<el-table-column prop="createTime" label="创建时间" width="180">
				</el-table-column>
				<el-table-column label="操作" prop="id" width="100" fixed="right" align="center">
					<template slot-scope="scope">
						<el-button size="mini" type="primary" @click="shouyiDels(scope.row)">收益详情
						</el-button>
					</template>
				</el-table-column>
			</el-table>
			<div class="nf-pagination-wrap">
				<el-pagination @size-change="handleSizeChange3" @current-change="handleCurrentChange3"
					:page-sizes="[10, 20, 30, 40, 50, 100]" :page-size="limit" :current-page="page"
					layout="total,sizes, prev, pager, next" :total="tableData2.totalCount">
				</el-pagination>
			</div>
		</div>

		<!-- 收益详情 -->
		<el-dialog title="收益详情" :visible.sync="dialogFormVisible1" center>
			<div class="nf-dialog-filter">
				<el-form :inline="true" class="nf-filter-form">
					<el-form-item label="申请类型">
						<el-select filterable v-model="classify" class="nf-dc-select" @change="animeDat3(classify)">
							<el-option v-for="item in classifyList" :key="item.value" :label="item.title"
								:value="item.id">
							</el-option>
						</el-select>
					</el-form-item>
				</el-form>
			</div>
			<el-table v-loading="tableDataLoading1" :data="shouyiData.records">
				<el-table-column prop="id" label="编号" width="80">
				</el-table-column>
				<el-table-column prop="title" label="标题" width="180">
				</el-table-column>
				<el-table-column prop="content" label="内容" width="250">
				</el-table-column>
				<el-table-column prop="money" label="类型" width="100">
					<template slot-scope="scope">
						<span v-if="scope.row.classify == 5">订单</span>
						<span v-if="scope.row.classify == 6">礼物</span>
					</template>
				</el-table-column>
				<el-table-column prop="money" label="收益" width="100">
					<template slot-scope="scope">
						<span class="nf-money-plus" v-if="scope.row.type == 1"> + {{ scope.row.money }}</span>
						<span class="nf-money-minus" v-if="scope.row.type == 2"> - {{ scope.row.money }}</span>
					</template>
				</el-table-column>
				<el-table-column prop="createTime" label="创建时间" width="180">
				</el-table-column>
			</el-table>
			<div class="nf-pagination-wrap">
				<el-pagination @size-change="handleSizeChange2" @current-change="handleCurrentChange2"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit1" :current-page="page1"
					layout="total,sizes, prev, pager, next,jumper" :total="shouyiData.total">
				</el-pagination>
			</div>
		</el-dialog>
	</div>
</template>

<script>
	export default {
		data() {
			return {
				limit: 10,
				page: 1,
				limit1: 10,
				page1: 1,
				phone: '',
				status: '',

				id: '',
				tableDataLoading: false,
				tableDataLoading1: false,
				dialogFormVisible: false,
				dialogFormVisible1: false,
				tableData: [],
				tableData2: {},

				userName: '',
				taskStat: {},
				startTime: '',
				endTime: '',
				info: {
					stockDate: this.getNowTime(), //日期
				},
				info1: {
					stockDate1: this.getNowTime1(), //日期
				},
				info2: {
					stockDate2: this.getNowTime2(), //日期
				},
				flag: 1,
				flags: [{
					value: 1,
					label: '按天查询'
				}, {
					value: 2,
					label: '按月查询'
				}, {
					value: 3,
					label: '按年查询'
				}],
				shouyiData: {},
				classify: 5,
				classifyList: [{
						id: 5,
						title: '订单'
					},
					{
						id: 6,
						title: '礼物'
					}
				],
				userId: '',
			}
		},
		methods: {
			//处理默认选中当前日期
			getNowTime1() {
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
				var defaultDate = `${year}-${month}-${date} ${hh}:${mm}:${ss}`;
				return defaultDate;
				this.$set(this.info, "stockDate", defaultDate);
			},
			getNowTime2() {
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
				var defaultDate = `${year}-${month}-${date} ${hh}:${mm}:${ss}`;
				return defaultDate;
				this.$set(this.info, "stockDate", defaultDate);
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
				var defaultDate = `${year}-${month}-${date} ${hh}:${mm}:${ss}`;
				return defaultDate;
				this.$set(this.info, "stockDate", defaultDate);
			},
			timeDate() {
				this.classifySelect()
				this.taskdataSelect()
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
			// 订单分析选择日期
			animeOrder() {
				this.classifySelect()
				this.taskdataSelect()
			},
			// 订单分析年月日
			orderfenxi(value) {
				let vanumber = value
				if (vanumber === 1) {
					this.flag = 1
					this.classifySelect()
					this.taskdataSelect()
				}
				if (vanumber === 2) {
					this.flag = 2
					this.classifySelect()
					this.taskdataSelect()
				}
				if (vanumber === 3) {
					this.flag = 3
					this.classifySelect()
					this.taskdataSelect()
				}
			},
			handleSizeChange(val) {
				this.limit = val
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val
				this.dataSelect()
			},
			handleSizeChange2(val) {
				this.limit1 = val
				this.shouyiSelect()
			},
			handleCurrentChange2(val) {
				this.page1 = val
				this.shouyiSelect()
			},
			handleSizeChange3(val) {
				this.limit = val
				this.taskdataSelect()
			},
			handleCurrentChange3(val) {
				this.page = val
				this.taskdataSelect()
			},


			// 手机号搜索
			phoneSelect() {
				this.page = 1
				this.limit = 10
				this.taskdataSelect()
			},
			// 重置
			cleans2() {
				this.phone = ''
				this.status = ''
				this.userName = ''
				this.page = 1
				this.taskdataSelect()
			},
			// 查询
			select() {
				this.page = 1
				this.limit = 10
				this.dataSelect()
			},
			// 重置
			cleans() {
				this.page = 1
				this.phone = ''
				this.status = 0
				this.content = ''
				this.dataSelect()
			},
			// select选择事件
			animeDat(state) {
				this.page = 1
				this.dataSelect()
			},
			animeDat2(state) {
				this.page = 1
				this.taskdataSelect()
			},
			// 获取派单数据列表
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('help/selectStatusHelpOrder'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'phone': this.phone,
						'status': this.status,
						'content': this.content
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.tableData = returnData
				})
			},
			// 获取接单数据列表
			taskdataSelect() {
				this.tableDataLoading = true
				this.consortiaId = this.$route.query.consortiaId
				this.$http({
					url: this.$http.adornUrl('consortia/selectConsortiaPersonMoneyList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'consortiaId': this.consortiaId
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.tableData2 = returnData

				})
			},
			// 商铺统计
			classifySelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('consortia/selectConsortiaMoney'),
					method: 'get',
					params: this.$http.adornParams({
						'consortiaId': this.consortiaId,
						// 'startTime': this.startTime,
						// 'endTime': this.endTime
						'time': this.info.stockDate,
						'flag': this.flag,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.taskStat = returnData
				})
			},
			// 返回上一级
			prev() {
				this.$router.back()
			},
			// 收益详情
			shouyiDels(row) {
				this.classify = 5
				this.userId = row.userId
				this.shouyiSelect()
				this.dialogFormVisible1 = true
			},
			// 收益详情数据
			shouyiSelect() {
				this.tableDataLoading1 = true
				this.$http({
					url: this.$http.adornUrl('consortia/selectConsortiaPersonMoneyDetails'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page1,
						'limit': this.limit1,
						'userId': this.userId,
						'consortiaId': this.consortiaId,
						'classify': this.classify
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading1 = false
					let returnData = data.data
					this.shouyiData = returnData
				})
			},
			animeDat3() {

				this.page1 = 1
				this.shouyiSelect()
			},
		},
		mounted() {
			this.consortiaId = this.$route.query.consortiaId
			this.classifySelect()
			this.taskdataSelect()

		},
		watch: {
			'$route': 'taskdataSelect'

		}
	}
</script>

<style scoped>
	.nf-dc-page {
		overflow-x: hidden;
	}

	.nf-back-link {
		display: inline-flex;
		align-items: center;
		gap: 4px;
		margin-bottom: 12px;
		font-size: 14px;
		color: var(--nf-text-secondary, #909399);
		text-decoration: none;
	}

	.nf-back-link:hover {
		color: var(--nf-brand, #ff56b6);
	}

	.nf-back-link__icon {
		width: 1.2em;
		height: 1.2em;
	}

	.nf-dc-select {
		width: 150px;
	}

	.nf-dc-date {
		width: 200px;
	}

	.nf-kpi-section {
		margin-bottom: 12px;
	}

	.nf-kpi-grid {
		display: grid;
		grid-template-columns: repeat(4, 1fr);
		gap: 12px;
	}

	.nf-kpi-card {
		background: var(--nf-card-bg, #fff);
		border: 1px solid var(--nf-border, #E8EAED);
		border-radius: 8px;
		padding: 16px;
		box-shadow: var(--nf-shadow-card, 0 1px 4px rgba(0, 0, 0, .06));
	}

	.nf-kpi-card__label {
		font-size: 13px;
		color: var(--nf-text-secondary, #909399);
		margin-bottom: 8px;
		line-height: 1.4;
	}

	.nf-kpi-card__value {
		font-size: 22px;
		font-weight: 600;
		color: var(--nf-brand, #ff56b6);
		line-height: 1.3;
	}

	.nf-kpi-card__unit {
		font-size: 13px;
		font-weight: 400;
		color: var(--nf-text-secondary, #909399);
		margin-left: 4px;
	}

	.nf-table-card__head {
		display: flex;
		align-items: center;
		gap: 8px;
		margin-bottom: 12px;
		font-size: 14px;
		font-weight: 600;
		color: var(--nf-text-primary, #303133);
	}

	.nf-table-card__head i {
		color: var(--nf-brand, #ff56b6);
		font-size: 16px;
	}

	.nf-pagination-wrap {
		text-align: center;
		margin-top: 12px;
		padding-top: 12px;
		border-top: 1px solid var(--nf-border, #E8EAED);
	}

	.nf-table-thumb {
		width: 40px;
		height: 40px;
		object-fit: cover;
		border-radius: 6px;
		border: 1px solid var(--nf-border, #E8EAED);
	}

	.nf-text-accent {
		color: var(--nf-brand, #ff56b6);
	}

	.nf-text-link {
		cursor: pointer;
	}

	.nf-text-link:hover {
		text-decoration: underline;
	}

	.nf-text-muted {
		color: var(--nf-text-secondary, #909399);
		font-size: 13px;
	}

	.nf-dialog-filter {
		margin-bottom: 12px;
	}

	.nf-money-plus {
		color: #67c23a;
	}

	.nf-money-minus {
		color: #f56c6c;
	}
</style>
