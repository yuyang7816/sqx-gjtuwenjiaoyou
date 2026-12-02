<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">活动匹配</span>
			<h2 class="nf-page-hero__title">报名记录</h2>
			<p class="nf-page-hero__desc">查看用户活动报名记录，支持按状态、昵称、手机号与活动名称筛选，以及取消报名与删除操作</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
				<el-form-item label="状态">
					<el-select v-model="status" class="nf-filter-select" @change="animeDat2(status)">
						<el-option v-for="item in homeData1" :key="item.value" :label="item.name" :value="item.id">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="用户昵称">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入用户昵称"
						v-model="minMoney"></el-input>
				</el-form-item>
				<el-form-item label="报名用户手机号">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入报名用户手机号"
						v-model="maxMoney"></el-input>
				</el-form-item>
				<el-form-item label="活动名称">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入活动名称"
						v-model="couponName"></el-input>
				</el-form-item>
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-search" @click="select">查询</el-button>
					<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans">重置</el-button>
				</el-form-item>
			</el-form>
		</div>

		<div class="nf-table-card">
		<el-table v-loading="tableDataLoading" :data="tableData.list">
			<el-table-column prop="activityApplyId" label="编号" width="80" fixed="left">
			</el-table-column>
			<el-table-column prop="userName" label="发布用户">
				<template slot-scope="scope">
					　<span v-if="scope.row.activity" class="nf-link-name" @click="updatesvideo(scope.row.activity.userId)">
						{{scope.row.activity.userEntity? scope.row.activity.userEntity.userName : '未绑定'}}
					</span>
				</template>
			</el-table-column>

			<el-table-column prop="phone"  label="报名用户手机号">
				<template slot-scope="scope">
					<span>{{scope.row.userEntity? scope.row.userEntity.phone : '未绑定'}}</span>
				</template>
			</el-table-column>
			<el-table-column prop="userName" label="报名用户">
				<template slot-scope="scope">
					　<span v-if="scope.row.userEntity" class="nf-link-name" @click="updatesvideo(scope.row.userEntity.userId)">
						{{scope.row.userEntity? scope.row.userEntity.userName : '未绑定'}}
					</span>
				</template>
			</el-table-column>
			<el-table-column prop="activity.activityName" label="活动名称">
			</el-table-column>
			<el-table-column prop="activity.activityPhone" label="活动联系电话">
			</el-table-column>
			<el-table-column prop="activity.activityCity" label="活动城市">
			</el-table-column>
			<el-table-column prop="activity.activityDate" label="活动时间">
			</el-table-column>
			<el-table-column prop="phone" label="性别">
				<template slot-scope="scope">
					<span>{{scope.row.sex==1 ? '男' : '女'}}</span>
				</template>
			</el-table-column>
			<el-table-column prop="role" label="角色">
				<template slot-scope="scope">
					<span v-if="scope.row.role==1">猫</span>
					<span v-else-if="scope.row.role==2">老鼠</span>
					<span v-else>未分配角色</span>
				</template>
			</el-table-column>
			<el-table-column prop="ordersNo" label="订单号">
			</el-table-column>
			<el-table-column prop="payMoney" label="支付金额">
				<template slot-scope="scope">
					　<span style="color: red;cursor: pointer;"
						@click="updatesvideo(scope.row.payMoney)">{{scope.row.payMoney?scope.row.payMoney:'0'}}</span>
				</template>
			</el-table-column>
			<el-table-column prop="nickName" label="一级佣金">
				<template slot-scope="scope">
					　<span style="color: red;cursor: pointer;"
						@click="updatesvideo(scope.row.zhiUserId)">{{scope.row.zhiMoney?scope.row.zhiMoney:'0'}}</span>
				</template>
			</el-table-column>
			<el-table-column prop="zhiUserName" label="一级用户昵称">
				<template slot-scope="scope">
					　<span style="color: #13ce66;cursor: pointer;"
						@click="updatesvideo(scope.row.zhiUserId)">{{scope.row.zhiUserName?scope.row.zhiUserName:'-'}}</span>
				</template>
			</el-table-column>
			<el-table-column prop="nickName" label="二级佣金">
				<template slot-scope="scope">
					　<span style="color: red;cursor: pointer;"
						@click="updatesvideo(scope.row.feiUserId)">{{scope.row.feiMoney?scope.row.feiMoney:'0'}}</span>
				</template>
			</el-table-column>
			<el-table-column prop="feiUserName" label="二级用户昵称">
				<template slot-scope="scope">
					　<span style="color: #13ce66;cursor: pointer;"
						@click="updatesvideo(scope.row.zhiUserId)">{{scope.row.feiUserName?scope.row.feiUserName:'-'}}</span>
				</template>
			</el-table-column>
			<el-table-column prop="pingMoney" label="平台佣金">
				<template slot-scope="scope">
					　<span style="color: red;cursor: pointer;" >{{scope.row.pingMoney?scope.row.pingMoney:'0'}}</span>
				</template>
			</el-table-column>
			<el-table-column prop="runDistances" label="运动距离">
			</el-table-column>
			<el-table-column prop="reviveNum" label="复活次数">
			</el-table-column>
			<el-table-column prop="createTime" label="创建时间">
			</el-table-column>
			<el-table-column label="状态" width="120">
				<template slot-scope="scope">
					<span v-if="scope.row.status==1" style="color: #f56c6c;">已报名</span>
					<span v-if="scope.row.status==2" style="color: #4f9dec;" >游戏中</span>
					<span v-if="scope.row.status==3" style="color: #f56c6c;">已结束</span>
					<span v-if="scope.row.status==4" style="color: chocolate;">已签到</span>
					<span v-if="scope.row.status==5" style="color: #999;" >已取消</span>
				</template>
			</el-table-column>
			<el-table-column prop="createTime" fixed="right" label="操作" width="120">
				<template slot-scope="scope">
					<el-button size="mini" style="margin: 2px;" type="primary" plain :disabled="!isAuth('matching:quxiao')"
						v-if="scope.row.status!=5" @click="cancelOrder(scope.row,2)">取消报名</el-button>
					<el-button size="mini" style="margin: 2px;" type="warning" :disabled="!isAuth('matching:delete')"
						@click="deleteOrder(scope.row)" v-if="scope.row.status==3||scope.row.status==5">删除</el-button>
				</template>
			</el-table-column>
		</el-table>
			<div class="nf-pagination-wrap">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
					layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
				</el-pagination>
			</div>
		</div>
		<!-- 任务拒绝弹框 -->
		<el-dialog title="任务拒绝" :visible.sync="dialogFormVisible" center>
			<div style="margin-bottom: 10px;">
				<span
					style="width: 200px;display: inline-block;text-align: right;position: relative;top: -70px;">拒绝理由：</span>
				<el-input style="width:50%;" v-model="content" type="textarea" :rows="4" placeholder="请输入拒绝理由">
				</el-input>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible = false">取 消</el-button>
				<el-button type="primary" @click="refuseto()">确 定</el-button>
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
				content: '',
				status: '',
				statesnum: [{
						value: '',
						label: '全部'
					},
					{
						value: 0,
						label: '待审核'
					}, {
						value: 1,
						label: '审核成功'
					}, {
						value: 2,
						label: '拒绝'
					}
				],
				userName: '',
				activeName: 'first',
				tableDataLoading: false,
				dialogFormVisible: false,
				tableData: {},
				checkBoxData: [], //多选框选择的值
				couponName: '',
				homeData1: [{
						id: 0,
						name: '全部'
					},
					{
						id: 1,
						name: '已报名'
					},
					{
						id: 2,
						name: '游戏中'
					},
					{
						id: 3,
						name: '已结束'
					},
					{
						id: 4,
						name: '已签到'
					},
					{
						id: 5,
						name: '已取消'
					}
				],
				status: 0,
				maxMoney: '',
				minMoney: '',
				times: '',
				sex: 0, //1男 2女 不限0
				sexList: [{
						value: 0,
						label: '不限'
					},
					{
						value: 1,
						label: '男'
					}, {
						value: 2,
						label: '女'
					}
				],
				info: {
					stockDate: this.getNowTime(), //日期
				},
			}
		},
		methods: {
			// 详情跳转
			updatesvideo(userId) {
				if (userId) {
					this.$router.push({
						path: '/userDetail',
						query: {
							userId: userId
						}
					})
				}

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
			// 多选
			changeFun(val) {
				this.checkBoxData = val;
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
				this.limit = val;
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val;
				this.dataSelect()
			},
			//任务通过
			passClick(id) {
				this.status = 1
				this.content = '同意'
				var ids = id ? [id] : this.checkBoxData.map(item => {
					return item.id
				})
				this.$http({
					url: this.$http.adornUrl(
						`student/auditStudentAuthentication/${ids}/${this.status}/${this.content}`),
					method: 'post',
					data: this.$http.adornData({})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.content = ''
								this.status = ''
								this.dataSelect()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'error',
							duration: 1500,
							onClose: () => {
								this.content = ''
								this.status = ''
								this.dataSelect()
							}
						})
					}
				})
			},
			//单条任务通过
			passClicks(row) {
				this.status = 1
				this.content = '同意'
				this.$http({
					url: this.$http.adornUrl(`userCertification/auditorUserCertification`),
					method: 'post',
					params: this.$http.adornParams({
						'status': this.status,
						'userId': row.userId,
						'remek': ''
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.content = ''
								this.status = ''
								this.dataSelect()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'error',
							duration: 1500,
							onClose: () => {
								this.content = ''
								this.status = ''
								this.dataSelect()
							}
						})
					}
				})
			},
			//任务拒绝
			refuseClick(rows) {
				this.status = 2
				this.helpTakeId = rows.userId
				this.content = ''
				this.dialogFormVisible = true
			},
			refuseto() {
				if (this.content == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入拒绝理由',
						type: 'warning'
					});
					return
				}
				this.$http({
					url: this.$http.adornUrl(`userCertification/auditorUserCertification`),
					method: 'post',
					params: this.$http.adornParams({
						'status': this.status,
						'userId': this.helpTakeId,
						'remek': this.content
					})
				}).then(({
					data
				}) => {
					this.dialogFormVisible = false
					this.$message({
						message: '操作成功',
						type: 'success',
						duration: 1500,
						onClose: () => {
							this.content = ''
							this.status = ''
							this.dataSelect()
						}
					})
				})
			},
			// 查询
			select() {
				this.page = 1
				this.limit = 10
				this.dataSelect()
			},
			// 重置
			cleans() {
				this.status = ''
				this.couponName = ''
				this.userName = ''
				this.maxMoney = ''
				this.minMoney = ''
				this.dataSelect()
			},
			// 获取派单数据列表
			dataSelect() {
				// if(this.times){}
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('activityApply/selectActivityApplyList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'activityId':'',
						'activityName':this.couponName,
						'userName':this.minMoney,
						'phone':this.maxMoney,
						'status':this.status,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					if(data.data.list.length>0){
						for(var i in data.data.list){
							let payMoney = ''
							let zhiMoney = ''
							let feiMoney = ''
							if(data.data.list[i].payMoney){
								 payMoney = Number(data.data.list[i].payMoney)
							}else{
								 payMoney = 0
							}
							if(data.data.list[i].zhiMoney){
								 zhiMoney = Number(data.data.list[i].zhiMoney)
							}else{
								 zhiMoney = 0
							}
							if(data.data.list[i].feiMoney){
								 feiMoney = Number(data.data.list[i].feiMoney)
							}else{
								 feiMoney = 0
							}
							data.data.list[i].pingMoney = (payMoney - zhiMoney - feiMoney).toFixed(2)
						}
					}
					let returnData = data.data;
					this.tableData = returnData
				})
			},
			// 获取游戏分类启用列表
			homeSelect() {

				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl(`game/queryGame`),
					method: 'get',
					params: this.$http.adornParams({})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.homeData1 = [{
						id: '',
						gameName: '全部'
					}]
					if (data.data) {
						for (var i in data.data) {
							this.homeData1.push(data.data[i])
							data.data[i].state = Number(data.data[i].state)
						}
					}
					this.homeData = data.data
				})
			},
			// 筛选信息
			animeDat2(state) {
				this.dataSelect()
			},
			// 订单分析选择日期
			animeOrder() {
				this.dataSelect()
			},
			cancelOrder(row, status) {
				let content = '确定取消报名？'

				this.$confirm(content, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('activityApply/cancelActivityApply'),
						method: 'post',
						params: this.$http.adornParams({
							'activityApplyId': row.activityApplyId
						})
					}).then(({
						data
					}) => {
						if(data.code==0){
							this.$message({
								message: '操作成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dataSelect()
								}
							})
						}else{
							this.$message({
								message: data.msg,
								type: 'warning',
								duration: 1500,
								onClose: () => {
								}
							})
						}

					})
				})
			},
			// 删除
			deleteOrder(row){
				this.$confirm('确定删除此订单', '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('activityApply/deleteActivityApply'),
						method: 'post',
						params: this.$http.adornParams({
							'activityApplyId': row.activityApplyId
						})
					}).then(({
						data
					}) => {
						if(data.code==0){
							this.$message({
								message: '操作成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dataSelect()
								}
							})
						}else{
							this.$message({
								message: data.msg,
								type: 'warning',
								duration: 1500,
								onClose: () => {
								}
							})
						}

					})
				})
			}
		},
		mounted() {
			this.dataSelect()
			// this.homeSelect()
		}
	};
</script>

<style scoped="scoped">
	.nf-list-page {
		min-width: 0;
	}

	.nf-filter-select {
		width: 150px;
	}

	.nf-filter-input {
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
