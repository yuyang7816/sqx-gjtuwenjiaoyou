<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">订单中心</span>
			<h2 class="nf-page-hero__title">第三方订单</h2>
			<p class="nf-page-hero__desc">查看第三方联盟订单列表，支持按状态、品牌、订单号、商品名称、用户昵称、电话及时间范围筛选</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
				<el-form-item label="订单状态">
					<el-select v-model="tkstatus" class="nf-filter-select" placeholder="请选择类型" @change="select()">
						<el-option v-for="item in orderStatus" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="品牌">
					<el-select v-model="balance" class="nf-filter-select" placeholder="请选择类型" @change="select()">
						<el-option v-for="item in closeStatus" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="订单号">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="输入订单号查询"
						v-model="tradeId"></el-input>
				</el-form-item>
				<el-form-item label="商品名称">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="输入商品名称"
						v-model="invitation"></el-input>
				</el-form-item>
				<el-form-item label="用户昵称">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="输入用户昵称"
						v-model="userName"></el-input>
				</el-form-item>
				<el-form-item label="电话">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="输入电话"
						v-model="phone"></el-input>
				</el-form-item>
				<el-form-item label="开始时间">
					<el-date-picker class="nf-filter-date" v-model="from" align="right"
						type="datetime" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间">
					</el-date-picker>
				</el-form-item>
				<el-form-item label="结束时间">
					<el-date-picker class="nf-filter-date" v-model="relationid" align="right"
						type="datetime" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择结束时间">
					</el-date-picker>
				</el-form-item>
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-search" @click="select">查询</el-button>
					<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans">重置</el-button>
					<!-- <el-button size="mini" type="primary" icon="el-icon-refresh" :disabled="!isAuth('order:sync')" @click="synOrder">同步订单</el-button>
					<el-button size="mini" type="success" icon="el-icon-download" @click="derive">导出Excel</el-button> -->
				</el-form-item>
			</el-form>
		</div>

		<el-tabs v-model="activeName" @tab-click="handleClick" class="nf-tabs-bar">
			<el-tab-pane label="全部订单" name="first">
				<div class="nf-table-card">
					<el-table v-loading="tableDataLoading" :data="tableData.list">
						<el-table-column prop="actId" label="编号" width="80" fixed="left">
						</el-table-column>
						<el-table-column prop="userName" label="用户昵称" width="160">
							<template slot-scope="scope">
								<span class="nf-text-accent nf-text-link"
									@click="memberClick(scope.row.sid)">{{ scope.row.userName }}</span>
							</template>
						</el-table-column>
						<el-table-column prop="phone" label="电话" width="160">
						</el-table-column>
						<el-table-column prop="actName" label="活动名称" width="200">
						</el-table-column>
						<el-table-column prop="orderSn" label="订单号" width="160">
						</el-table-column>
						<el-table-column prop="orderTitle" label="商品名称" width="200">
						</el-table-column>
						<el-table-column prop="jtkShareRate" label="佣金比例" width="100">
						</el-table-column>
						<el-table-column prop="jtkShareFee" label="佣金" width="170">
						</el-table-column>
						<el-table-column prop="orderPrice" label="商品单价" width="120">
						</el-table-column>
						<el-table-column prop="payPrice" label="实际付款金额">
						</el-table-column>
						<el-table-column prop="createTime" label="下单时间" width="160">
						</el-table-column>
						<el-table-column prop="payTime" label="付款时间" width="160">
						</el-table-column>
						<el-table-column prop="brandId" label="品牌">
							<template slot-scope="scope">
								<span v-if="scope.row.brandId == 1">美团</span>
								<span v-if="scope.row.brandId == 2">饿了么</span>
								<span v-if="scope.row.brandId == 3">拼多多</span>
								<span v-if="scope.row.brandId == 4">京东</span>
								<span v-if="scope.row.brandId == 5">肯德基</span>
								<span v-if="scope.row.brandId == 6">电影</span>
								<span v-if="scope.row.brandId == 7">麦当劳</span>
								<span v-if="scope.row.brandId == 8">话费充值</span>
								<span v-if="scope.row.brandId == 9">百果园</span>
								<span v-if="scope.row.brandId == 10">奈雪的茶</span>
								<span v-if="scope.row.brandId == 11">瑞幸咖啡</span>
								<span v-if="scope.row.brandId == 12">星巴克</span>
								<span v-if="scope.row.brandId == 13">喜茶</span>
								<span v-if="scope.row.brandId == 14">唯品会</span>
								<span v-if="scope.row.brandId == 15">滴滴/花小猪</span>
								<span v-if="scope.row.brandId == 16">汉堡王</span>
								<span v-if="scope.row.brandId == 17">高德打车</span>
								<span v-if="scope.row.brandId == 18">电费充值</span>
								<span v-if="scope.row.brandId == 19">会员充值</span>
								<span v-if="scope.row.brandId == 20">特价快递</span>
								<span v-if="scope.row.brandId == 21">联联周边游</span>
								<span v-if="scope.row.brandId == 22">抖音联盟</span>
								<span v-if="scope.row.brandId == 23">必胜客</span>
								<span v-if="scope.row.brandId == 24">旅划算</span>
								<span v-if="scope.row.brandId == 25">大牌餐券</span>
								<span v-if="scope.row.brandId == 26">千千惠生活</span>
								<span v-if="scope.row.brandId == 27">流量卡</span>
								<span v-if="scope.row.brandId == 28">同程出行</span>
								<span v-if="scope.row.brandId == 29">华莱士</span>
								<span v-if="scope.row.brandId == 30">T3出行</span>
								<span v-if="scope.row.brandId == 31">景点门票</span>
								<span v-if="scope.row.brandId == 32">淘宝</span>
								<span v-if="scope.row.brandId == 33">库迪咖啡</span>
								<span v-if="scope.row.brandId == 34">携程旅行</span>
								<span v-if="scope.row.brandId == 35">分销酒店</span>
								<span v-if="scope.row.brandId == 36">美团赚</span>
							</template>
						</el-table-column>
						<el-table-column prop="statusDesc" label="状态描述" width="160">
						</el-table-column>
						<el-table-column prop="invalidReason" label="失效原因" width="160">
						</el-table-column>
						<el-table-column fixed="right" prop="status" label="状态">
							<template slot-scope="scope">
								<span v-if="scope.row.status == 0">未付款</span>
								<span v-if="scope.row.status == 1">已付款</span>
								<span v-if="scope.row.status == 2">待结算</span>
								<span v-if="scope.row.status == 3">已结算</span>
								<span v-if="scope.row.status == 4">无效订单</span>
							</template>
						</el-table-column>
					</el-table>
					<div class="nf-pagination-wrap">
						<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
							:page-sizes="[10,20,30,40,50]" :page-size="size" :current-page="page"
							layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
						</el-pagination>
					</div>
				</div>
			</el-tab-pane>
		</el-tabs>
	</div>
</template>

<script>
	export default {
		data() {
			return {
				size: 10,
				page: 1,
				balance: '',
				invitation: '',
				relationid: '',
				tradeId: '',
				invitValue: '',
				value: '',
				content: '',
				tkstatus: '',
				totalnum: 0,
				valuenum: '',
				from: '',
				activeName: 'first',
				tableDataLoading: false,
				tableData: [],
				orderStatus: [{ //0：未付款 1：已付款 2：待结算 3：已结算 4：无效订单
					value: '',
					label: '全部'
				}, {
					value: 0,
					label: '未付款'
				}, {
					value: 1,
					label: '已付款'
				}, {
					value: 2,
					label: '待结算'
				}, {
					value: 3,
					label: '已结算'
				}, {
					value: 4,
					label: '无效订单'
				}],
				//1 美团 2 饿了么 3 拼多多 4 京东 5 肯德基 6 电影 7 麦当劳 8 话费充值 9 百果园 10 奈雪的茶 11 瑞幸咖啡 12 星巴克 13 喜茶 14 唯品会 15 滴滴/花小猪 16 汉堡王 17 高德打车 18 电费充值 19 会员充值 20 特价快递 21 联联周边游 22 抖音联盟 23 必胜客 24 旅划算 25 大牌餐券 26 千千惠生活 27 流量卡 28 同程出行 29 华莱士 30 T3出行 31 景点门票 32 淘宝 33 库迪咖啡 34 携程旅行 35 分销酒店 36 美团赚
				closeStatus: [{value: '',label: '全部'}, {value: 1,label: '美团'}, {value: 2,label: '饿了么'}, {value: 3,label: '拼多多'}, {value: 4,label: '京东'}, {value: 5,label: '肯德基'},
					{value: 6,label: '电影'}, {value: 7,label: '麦当劳'}, {value: 8,label: '话费充值'}, {value: 9,label: '百果园'}, {value: 10,label: '奈雪的茶'},
					{value: 11,label: '瑞幸咖啡'}, {value: 12,label: '星巴克'}, {value: 13,label: '喜茶'}, {value: 14,label: '唯品会'}, {value: 15,label: '滴滴/花小猪'},
					{value: 16,label: '汉堡王'}, {value: 17,label: '高德打车'}, {value: 18,label: '电费充值'}, {value: 19,label: '会员充值'}, {value: 20,label: '特价快递'},
					{value: 21,label: '联联周边游'}, {value: 22,label: '抖音联盟'}, {value: 23,label: '必胜客'}, {value: 24,label: '旅划算'}, {value: 25,label: '旅划算'},
					{value: 26,label: '千千惠生活'}, {value: 27,label: '流量卡'}, {value: 28,label: '同程出行'}, {value: 29,label: '华莱士'}, {value: 30,label: 'T3出行'},
					{value: 31,label: '景点门票'}, {value: 32,label: '淘宝'}, {value: 33,label: '库迪咖啡'}, {value: 34,label: '携程旅行'}, {value: 35,label: '分销酒店'},
					{value: 36,label: '美团赚'}, 
				],
				userName:'',
				phone:'',
			}
		},
		methods: {
			handleSizeChange(val) {
				this.size = val
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val
				this.dataSelect()
			},
			derive() {
				
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('order/orderListExcel'),
					method: 'get',
					responseType: 'blob',
					params: this.$http.adornParams({
						'balance': this.balance,
						'invitation': invitation,
						'tradeId': tradeId,
						'relation_id': relationid,
						'tk_status': this.tkstatus,
						'from': this.from,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let blob = new Blob([data], {
						type: 'application/vnd.ms-excel,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
					})
					if (window.navigator.msSaveOrOpenBlob) {
						navigator.msSaveBlob(blob)
					} else {
						let url = window.URL.createObjectURL(blob)
						let elink = document.createElement('a')
						elink.download = '订单列表.xlsx'
						elink.style.display = 'none'
						elink.href = url
						document.body.appendChild(elink)
						elink.click()
						document.body.removeChild(elink)
					}
				})
			},
			handleClick(tab, event) {
				if (tab._props.label == '全部订单') {
					this.size = 10
					this.page = 1
					this.from = ''
					this.dataSelect()
				}


			},
			// 同步订单
			synOrder() {
				this.$http({
					url: this.$http.adornUrl('order/tallyOrder'),
					method: 'get',
					params: this.$http.adornParams({})
				}).then(({
					data
				}) => {
					if (data.status == 0) {
						this.$message({
							message: '订单同步中',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dataSelect()
							}
						})
					}
					if (data.status == -100) {
						this.$message({
							message: data.msg,
							type: 'error',
							duration: 1500,
						})
					}
				})
			},
			// 会员跳转详情页
			memberClick(userId) {
				if (userId) {
					this.$router.push({
						path: '/userDetail',
						query: {
							userId: userId
						}
					})
				}

			},
			
			// select自动选择
			selectTrigger() {
				this.dataSelect()
			},
			// 查询
			select() {
				this.page = 1
				this.dataSelect()
			},
			// 重置
			cleans() {
				this.relationid = ''
				this.invitation = ''
				this.invitValue = ''
				this.tradeId = ''
				this.tkstatus = ''
				this.balance = ''
				this.userName = ''
				this.phone = ''
				this.dataSelect()
			},
			// 获取数据列表
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('jtk/selectJktOrdersList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.size,
						'phone': this.phone,
						'userName': this.userName,
						'brandId': this.balance,
						'orderTitle': this.invitation,
						'orderSn': this.tradeId,
						'status': this.tkstatus,
						'startTime': this.from,
						'endTime': this.relationid,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let init = data.data;
					this.tableData = init
				})
			},
		},
		mounted() {
			this.select()
		}
	}
</script>

<style scoped="scoped">
	.nf-list-page {
		min-width: 0;
	}

	.nf-filter-input,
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

	.nf-tabs-bar {
		margin-bottom: 0;
	}

	.nf-tabs-bar >>> .el-tabs__header {
		margin-bottom: 0;
		background: var(--nf-card-bg, #fff);
		border: 1px solid var(--nf-border, #E8EAED);
		border-bottom: none;
		border-radius: 8px 8px 0 0;
		padding: 0 16px;
		box-shadow: var(--nf-shadow-card, 0 1px 4px rgba(0, 0, 0, 0.06));
	}

	.nf-tabs-bar >>> .el-tabs__content {
		overflow: visible;
	}

	.nf-tabs-bar .nf-table-card {
		margin-bottom: 0;
		border-radius: 0 0 8px 8px;
		margin-top: 0;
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

	.nf-text-link {
		cursor: pointer;
	}
</style>
