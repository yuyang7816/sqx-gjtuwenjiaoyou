<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">积分管理</span>
			<h2 class="nf-page-hero__title">充值记录</h2>
			<p class="nf-page-hero__desc">查看用户充值订单记录，支持按状态、用户名称、支付订单号、支付方式及时间范围筛选查询</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="timeDate2">
				<el-form-item label="状态">
					<el-select v-model="state" placeholder="请选择状态" class="nf-filter-select" @change="timeDate2()">
						<el-option v-for="item in states" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="用户名称">
					<el-input class="nf-filter-input" @keydown.enter.native="timeDate2" placeholder="请输入用户名称"
						v-model="userNameT"></el-input>
				</el-form-item>
				<el-form-item label="支付订单号">
					<el-input class="nf-filter-input" @keydown.enter.native="timeDate2" placeholder="请输入支付订单号"
						v-model="orderIdT"></el-input>
				</el-form-item>
				<!-- <el-form-item label="支付类型">
					<el-select v-model="typeT" placeholder="请选择支付类型" class="nf-filter-select" @change="timeDate2()">
						<el-option v-for="item in typeList" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
				</el-form-item> -->
				<el-form-item label="支付方式">
					<el-select v-model="classifyT" placeholder="请选择支付方式" class="nf-filter-select" @change="timeDate2()">
						<el-option v-for="item in classifyList" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="开始时间">
					<el-date-picker class="nf-filter-date" v-model="startTime" align="right" type="date"
						format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间">
					</el-date-picker>
				</el-form-item>
				<el-form-item label="截止时间">
					<el-date-picker class="nf-filter-date" v-model="endTime" align="right" type="date"
						format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择截止时间">
					</el-date-picker>
				</el-form-item>
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-search" @click="timeDate2">查询</el-button>
					<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="chongzhi">重置</el-button>
				</el-form-item>
			</el-form>
		</div>

		<div class="nf-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData.list">
				<el-table-column fixed prop="id" label="编号" width="80">
				</el-table-column>
				<el-table-column prop="userName" label="用户名称">
					<template slot-scope="scope">
						<span class="nf-text-accent nf-link"
							@click="updates(scope.row)">{{scope.row.userName ? scope.row.userName : '未绑定'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="orderId" label="支付订单号" width="250">
				</el-table-column>
				<el-table-column prop="money" label="支付金额" width="100">
				</el-table-column>
				<el-table-column label="支付类型" width="120">
					<template slot-scope="scope">
						<span v-if="scope.row.type == 1">订单</span>
						<span v-if="scope.row.type == 2">复活卡</span>
						<span v-if="scope.row.type == 3">开通会员</span>
						<span v-if="scope.row.type == 4">购买发布次数</span>
						<span v-if="scope.row.type == 5">店铺入驻费</span>
						<span v-if="scope.row.type == 6">达人认证缴费</span>
						<span v-if="scope.row.type == 7">金币充值</span>
						<span v-if="scope.row.type == 8">解锁群二维码</span>
					</template>
				</el-table-column>
				<el-table-column label="支付方式" width="120">
					<template slot-scope="scope">
						<!-- <span class="nf-text-accent" v-if="scope.row.classify == 1">微信</span>
						<span class="nf-text-accent" v-if="scope.row.classify == 2">支付宝</span> -->
						<span class="nf-text-accent" v-if="scope.row.classify == 1">app微信</span>
						<span class="nf-text-accent" v-else-if="scope.row.classify == 2">微信公众号</span>
						<span class="nf-text-accent" v-else-if="scope.row.classify == 3">微信小程序</span>
						<span class="nf-text-accent" v-else-if="scope.row.classify == 4">app支付宝</span>
						<span class="nf-text-accent" v-else-if="scope.row.classify == 5">h5支付宝</span>
						<span class="nf-text-accent" v-else-if="scope.row.classify == 6">零钱</span>
						<span class="nf-text-accent" v-else-if="scope.row.classify == 7">系统充值</span>
						<span class="nf-text-accent" v-else>暂无</span>
					</template>
				</el-table-column>
				<el-table-column label="状态" width="120">
					<template slot-scope="scope">
						<span class="nf-text-muted" v-if="scope.row.state == 0">待支付</span>
						<span class="nf-text-success" v-if="scope.row.state == 1">支付成功</span>
						<span class="nf-text-danger" v-if="scope.row.state == 2">支付失败</span>
						<span class="nf-text-accent" v-if="scope.row.state == 3">退款成功</span>
					</template>
				</el-table-column>
				<el-table-column prop="createTime" label="创建时间" width="170">
				</el-table-column>
				<el-table-column prop="payTime" label="支付时间" width="170">
				</el-table-column>
				<!-- <el-table-column label="操作" width="100">
					<template slot-scope="scope">
						<el-button size="mini" type="primary"
							:disabled="!isAuth('financeList:transfer') || scope.row.state != 1"
							@click="batchTk(scope.row)" style="margin: 5px 0pt;">退款
						</el-button>
					</template>
				</el-table-column> -->
			</el-table>
			<div class="nf-pagination-wrap">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
					layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
				</el-pagination>
			</div>
		</div>

		<el-dialog :title="title" :visible.sync="dialogFormVisible" center>
			<div style="margin-bottom: 10px;display: flex;">
				<span style="width: 200px;display: inline-block;text-align: right;">图片：</span>
				<div
					style=" width:148px;height:148px;border: 1px dashed #c0ccda;border-radius: 6px;text-align: center;line-height: 148px;">
					<el-upload class="avatar-uploader" v-model="memberImg" :action="$http.adornUrlUp('alioss/upload')"
						:show-file-list="false" :on-success="handleAvatarSuccess">
						<img v-if="memberImg" :src="memberImg" class="avatar"
							style="border-radius: 6px;width: 148px;height: 148px;" />
						<i v-else class="el-icon-plus avatar-uploader-icon"></i>
					</el-upload>
				</div>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">名称：</span>
				<el-input style="width:50%;" v-model="memberName" placeholder="请输入名称"></el-input>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">排序：</span>
				<el-input style="width:50%;" v-model="sort" placeholder="请输入排序"
					onkeyup="value=value.replace(/^(0+)|[^\d]+/g,'')"></el-input>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible = false">取 消</el-button>
				<el-button type="primary" @click="addNoticeTo()">确 定</el-button>
			</div>
		</el-dialog>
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
				tableData: [],
				memberName: '',
				memberImg: '',
				memberId: '',
				sort: '',
				title: '添加',
				startTime: '',
				endTime: '',
				info: {
					stockDate: this.getNowTime(), //日期
				},
				info2: {
					stockDate2: this.getNowTime2(), //日期
				},
				user_name: '',
				phone: '',
				state: 1,
				states: [{
						label: '全部',
						value: -1
					},
					{
						label: '待支付',
						value: 0
					},
					{
						label: '支付成功',
						value: 1
					},
					{
						label: '支付失败',
						value: 2
					},
					{
						label: '退款成功',
						value: 3
					}
				],
				userNameT: '',
				orderIdT: '',
				typeT: 7,
				classifyT: '',
				typeList: [{ //1 订单  2复活卡 3开通会员 4购买发布次数 5店铺入驻费 6达人认证缴费 7金币充值
						label: '全部',
						value: ''
					},
					{
						label: '订单',
						value: 1
					},
					{
						label: '开通会员',
						value: 3
					},
					{
						label: '购买发布次数',
						value: 4
					},
					{
						label: '店铺入驻费',
						value: 5
					},
					{
						label: '达人认证缴费',
						value: 6
					},
					{
						label: '金币充值',
						value: 7
					},
					{
						label: '解锁群二维码',
						value: 8
					}
				],
				classifyList: [{
						label: '全部',
						value: ''
					},
					{
						label: 'app微信',
						value: 1
					},
					{
						label: '微信公众号',
						value: 2
					},
					{
						label: '微信小程序',
						value: 3
					},
					{
						label: 'app支付宝',
						value: 4
					},
					{
						label: 'h5支付宝',
						value: 5
					},
					{
						label: '零钱',
						value: 6
					}
				],
			}
		},
		methods: {
			//处理默认选中当前日期
			getNowTime() {
				var now = new Date()
				var year = now.getFullYear() //得到年份
				var month = now.getMonth() //得到月份
				var date = now.getDate() //得到日期
				month = month + 1
				month = month.toString().padStart(2, '0')
				date = date.toString().padStart(2, '0')
				var defaultDate = `${year}-${month}-${date}`
				return defaultDate
				this.$set(this.info, 'stockDate', defaultDate)
			},
			//处理默认选中当前日期
			getNowTime2() {
				var now = new Date()
				var year = now.getFullYear() //得到年份
				var month = now.getMonth() - now.getMonth() //得到月份
				var date = now.getDate() - now.getDate() + 1 //得到日期
				month = month + 1
				month = month.toString().padStart(2, '0')
				date = date.toString().padStart(2, '0')
				var defaultDate = `${year}-${month}-${date}`
				return defaultDate
				this.$set(this.info, 'stockDate', defaultDate)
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
			// 获取数据列表
			dataSelect() {

				this.tableDataLoading = true
				// if (this.endTime == '') {
				// 	this.endTime = this.info.stockDate
				// }
				// if (this.startTime == '') {
				// 	this.startTime = this.info2.stockDate2
				// }
				this.$http({
					url: this.$http.adornUrl('cash/selectUserRecharge'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'state': this.state,
						'startTime': this.startTime,
						'endTime': this.endTime,
						'userName': this.userNameT,
						'orderNo': this.orderIdT,
						'type': this.typeT,
						'classify': this.classifyT,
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
			timeDate2() {
				this.page = 1
				this.dataSelect()
			},
			chongzhi() {
				this.page = 1
				this.state = ''
				this.userNameT = ''
				this.orderIdT = ''
				this.classifyT = ''
				this.startTime = ''
				this.endTime = ''
				this.dataSelect()
			},
			//上传成功
			handleAvatarSuccess(file) {
				this.memberImg = file.data
			},
			addNotice() {
				this.dialogFormVisible = true
			},
			handleCurrentChange(val) {
				this.page = val
				this.dataSelect()
			},
			handleSizeChange(val) {
				this.limit = val
				this.dataSelect()
			},
			// 添加banner图
			addNoticeTo() {
				if (this.memberImg == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请上传图片',
						type: 'warning'
					});
					return
				}
				if (this.memberName == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入名称',
						type: 'warning'
					});
					return
				}
				this.classify = 1
				if (this.title == '添加') {
					var url = 'member/insertMember'
				} else {
					var url = 'member/updateMember'
				}
				this.$http({
					url: this.$http.adornUrl(url),
					method: 'post',
					data: this.$http.adornData({
						'memberImg': this.memberImg,
						'memberId': this.memberId,
						'memberName': this.memberName,
						'sort': this.sort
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
							this.memberImg = ''
							this.memberId = ''
							this.memberName = ''
							this.sort = ''
							this.title = '添加'
							this.dataSelect()
						}
					})
				})
			},
			// 修改
			amendBanner(index, rows, a) {
				if (a == 1) {
					this.pl = 1
				} else {
					this.pl = 0
				}
				this.dialogFormVisible = true
				this.id = rows.id
				this.memberImg = rows.memberImg
				this.memberId = rows.memberId
				this.sort = rows.sort
				this.memberName = rows.memberName
				this.title = '修改'
			},
			// 修改
			amendNoticeTo() {
				this.$http({
					url: this.$http.adornUrl(
						`?memberId=${this.memberId}&memberImg=${this.memberImg}&sort=${this.sort}&memberName=${this.memberName}`
					),
					method: 'post',
					data: this.$http.adornData({})
				}).then(({
					data
				}) => {
					this.dialogFormVisible = false
					this.$message({
						message: '操作成功',
						type: 'success',
						duration: 1500,
						onClose: () => {
							this.dataSelect()
						}
					})
				})
			},
			//删除一级
			deletes(row) {
				let delid = row.memberId
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl(`member/deleteMemberById/?memberId=${delid}`),
						method: 'post',
						data: this.$http.adornData({})
					}).then(({
						data
					}) => {
						this.$message({
							message: '删除成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dataSelect()
							}
						})
					})
				}).catch(() => {})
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

	.nf-text-muted {
		color: #999;
	}

	.nf-text-success {
		color: #13ce66;
	}

	.nf-text-danger {
		color: #ff4949;
	}
</style>
