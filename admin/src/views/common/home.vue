<template>
	<div class="nf-dc-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">数据中心</span>
			<h2 class="nf-page-hero__title">首页概览</h2>
			<p class="nf-page-hero__desc">查看平台用户、支付与运营核心指标，支持按日期维度筛选分析</p>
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

		<div class="nf-kpi-section">
			<div class="nf-kpi-grid">
				<div class="nf-kpi-card">
					<div class="nf-kpi-card__label">总用户数</div>
					<div class="nf-kpi-card__value">
						<span>{{ tableData.totalUsers ? tableData.totalUsers : 0 }}</span>
						<span class="nf-kpi-card__unit">人</span>
					</div>
				</div>
				<div class="nf-kpi-card">
					<div class="nf-kpi-card__label">今日新增</div>
					<div class="nf-kpi-card__value">
						<span>{{ tableData.newToday ? tableData.newToday : 0 }}</span>
						<span class="nf-kpi-card__unit">人</span>
					</div>
				</div>
				<div class="nf-kpi-card">
					<div class="nf-kpi-card__label">本月新增</div>
					<div class="nf-kpi-card__value">
						<span>{{ tableData.newMonth ? tableData.newMonth : 0 }}</span>
						<span class="nf-kpi-card__unit">人</span>
					</div>
				</div>
				<div class="nf-kpi-card">
					<div class="nf-kpi-card__label">本年新增</div>
					<div class="nf-kpi-card__value">
						<span>{{ tableData.newYear ? tableData.newYear : 0 }}</span>
						<span class="nf-kpi-card__unit">人</span>
					</div>
				</div>
				<div class="nf-kpi-card">
					<div class="nf-kpi-card__label">总支付</div>
					<div class="nf-kpi-card__value">
						<span>{{ tableData.totalRevenue ? tableData.totalRevenue : 0 }}</span>
						<span class="nf-kpi-card__unit">元</span>
					</div>
				</div>
				<div class="nf-kpi-card">
					<div class="nf-kpi-card__label">今日支付</div>
					<div class="nf-kpi-card__value">
						<span>{{ tableData.todayRevenue ? tableData.todayRevenue : 0 }}</span>
						<span class="nf-kpi-card__unit">元</span>
					</div>
				</div>
				<div class="nf-kpi-card">
					<div class="nf-kpi-card__label">本月支付</div>
					<div class="nf-kpi-card__value">
						<span>{{ tableData.monthRevenue ? tableData.monthRevenue : 0 }}</span>
						<span class="nf-kpi-card__unit">元</span>
					</div>
				</div>
				<div class="nf-kpi-card">
					<div class="nf-kpi-card__label">本年支付</div>
					<div class="nf-kpi-card__value">
						<span>{{ tableData.yearRevenue ? tableData.yearRevenue : 0 }}</span>
						<span class="nf-kpi-card__unit">元</span>
					</div>
				</div>
			</div>
		</div>

		<div class="nf-dc-detail-card">
			<el-tabs v-model="activeName" @tab-click="handleClick" class="nf-dc-tabs">
				<el-tab-pane label="用户分析" name="first">
					<div class="nf-detail-grid">
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">总用户统计</span>
							<span class="nf-detail-item__value">{{ userStat.userCount ? userStat.userCount : 0 }}<em>人</em></span>
						</div>
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">手机号用户</span>
							<span class="nf-detail-item__value">{{ userStat.userPhoneCount ? userStat.userPhoneCount : 0 }}<em>人</em></span>
						</div>
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">APP渠道用户统计</span>
							<span class="nf-detail-item__value">{{ userStat.appCount ? userStat.appCount : 0 }}<em>人</em></span>
						</div>
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">小程序渠道用户统计</span>
							<span class="nf-detail-item__value">{{ userStat.wxCount ? userStat.wxCount : 0 }}<em>人</em></span>
						</div>
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">QQ渠道用户统计</span>
							<span class="nf-detail-item__value">{{ userStat.qq ? userStat.qq : 0 }}<em>人</em></span>
						</div>
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">微信渠道用户统计</span>
							<span class="nf-detail-item__value">{{ userStat.wx ? userStat.wx : 0 }}<em>人</em></span>
						</div>
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">男生数量</span>
							<span class="nf-detail-item__value">{{ userStat.manCount ? userStat.manCount : 0 }}<em>人</em></span>
						</div>
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">女生数量</span>
							<span class="nf-detail-item__value">{{ userStat.girlCount ? userStat.girlCount : 0 }}<em>人</em></span>
						</div>
					</div>
				</el-tab-pane>
				<el-tab-pane label="支付统计" name="sixth">
					<div class="nf-detail-grid">
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">总支付</span>
							<span class="nf-detail-item__value">{{ rechgeData.sumMoney ? rechgeData.sumMoney : 0 }}<em>元</em></span>
						</div>
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">微信小程序支付金额</span>
							<span class="nf-detail-item__value">{{ rechgeData.weiXinXCXMoney ? rechgeData.weiXinXCXMoney : 0 }}<em>元</em></span>
						</div>
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">微信APP支付金额</span>
							<span class="nf-detail-item__value">{{ rechgeData.weiXinAppMoney ? rechgeData.weiXinAppMoney : 0 }}<em>元</em></span>
						</div>
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">微信公众号支付金额</span>
							<span class="nf-detail-item__value">{{ rechgeData.weiXinGXHMoney ? rechgeData.weiXinGXHMoney : 0 }}<em>元</em></span>
						</div>
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">支付宝APP支付金额</span>
							<span class="nf-detail-item__value">{{ rechgeData.zhiFuBaoAppMoney ? rechgeData.zhiFuBaoAppMoney : 0 }}<em>元</em></span>
						</div>
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">支付宝H5支付金额</span>
							<span class="nf-detail-item__value">{{ rechgeData.zhiFuBaoH5Money ? rechgeData.zhiFuBaoH5Money : 0 }}<em>元</em></span>
						</div>
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">系统支付</span>
							<span class="nf-detail-item__value">{{ rechgeData.xiTongMoney ? rechgeData.xiTongMoney : 0 }}<em>元</em></span>
						</div>
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">退款金额</span>
							<span class="nf-detail-item__value">{{ rechgeData.refundMoney ? rechgeData.refundMoney : 0 }}<em>元</em></span>
						</div>
					</div>
				</el-tab-pane>
				<el-tab-pane label="动态统计" name="dongtai">
					<div class="nf-detail-grid">
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">动态总数</span>
							<span class="nf-detail-item__value">{{ totalCount ? totalCount : 0 }}<em>个</em></span>
						</div>
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">待审核数量</span>
							<span class="nf-detail-item__value">{{ auditIng ? auditIng : 0 }}<em>个</em></span>
						</div>
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">已发布数量</span>
							<span class="nf-detail-item__value">{{ auditEd ? auditEd : 0 }}<em>个</em></span>
						</div>
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">已下架数量</span>
							<span class="nf-detail-item__value">{{ auditOut ? auditOut : 0 }}<em>个</em></span>
						</div>
					</div>
				</el-tab-pane>
				<el-tab-pane label="待审核统计" name="daishenhe">
					<div class="nf-detail-grid">
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">个人实名认证待审核</span>
							<span class="nf-detail-item__value is-alert" @click="btnDsh(2)">{{ numberDts ? numberDts : 0 }}<em>个</em></span>
						</div>
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">动态待审核</span>
							<span class="nf-detail-item__value is-alert" @click="btnDsh(6)">{{ numberDtgl ? numberDtgl : 0 }}<em>个</em></span>
						</div>
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">提现待审核</span>
							<span class="nf-detail-item__value is-alert" @click="btnDsh(7)">{{ numberTxdsh ? numberTxdsh : 0 }}<em>个</em></span>
						</div>
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">投诉待审核</span>
							<span class="nf-detail-item__value is-alert" @click="btnDsh(8)">{{ numberTs ? numberTs : 0 }}<em>个</em></span>
						</div>
						<div class="nf-detail-item">
							<span class="nf-detail-item__label">注销待审核</span>
							<span class="nf-detail-item__value is-alert" @click="btnDsh(9)">{{ numberZx ? numberZx : 0 }}<em>个</em></span>
						</div>
					</div>
				</el-tab-pane>
			</el-tabs>
		</div>
	</div>
</template>

<script>
	//按需加载echarts
	import * as echarts from 'echarts/core';
	import {
		ToolboxComponent,
		TooltipComponent,
		GridComponent,
		LegendComponent
	} from 'echarts/components';
	import {
		LineChart
	} from 'echarts/charts';
	import {
		UniversalTransition
	} from 'echarts/features';
	import {
		CanvasRenderer
	} from 'echarts/renderers';
	export default {
		data() {
			return {
				limit: 5,
				page: 1,
				tableData: {},
				tableData2: {
					list: [],
					totalCount: 0
				},
				colonelData: [],
				commodityData: [],
				userjfData: [],
				incomeData: [],
				activeName: 'first',
				tableDataLoading: true,
				flag: 1,
				usersumData: {},
				taskStat: {},
				taskStatBm: {},
				data: '',
				time: '',
				platform: '',
				type: '',
				balance: -1,
				flag: 1,
				info: {
					stockDate: this.getNowTime(), //日期
				},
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
				userStat: {},
				phoneStat: 0,
				notphoneStat: 0, //未绑定手机号
				appStat: 0,
				weixinStat: 0,
				mpStat: 0,
				wapStat: 0,
				rechgeData: {},
				shouyiData: {},
				// 图表
				tableDataLoading1: true,
				tableDataLoading2: true,
				orderEcharts: {}, //活动折线图
				increaseEcharts: {}, //用户增长折线图
				selectDayDate: '',
				pickerOptions: {
					onPick: ({
						maxDate,
						minDate
					}) => {
						// 把选择的第一个日期赋值给一个变量。
						this.choiceDate = minDate.getTime()
						// 如何你选择了两个日期了，就把那个变量置空
						if (maxDate) this.choiceDate = ''
					},
					disabledDate: time => {
						// 如何选择了一个日期
						if (this.choiceDate) {
							// 7天的时间戳
							const one = 6 * 24 * 3600 * 1000
							// 当前日期 - one = 7天之前
							const minTime = this.choiceDate - one
							// 当前日期 + one = 7天之后
							const maxTime = this.choiceDate + one
							return (
								time.getTime() < minTime ||
								time.getTime() > maxTime
							)
						} else {
							return false
						}
					}
				},
				bodyStyle: {
					padding: '0'
				},
				selectYear: '',
				qiehuan_type: 1,
				lirunStat: {},

				sumincome: '',
				income: '',
				wxincome: '',
				zfbincome: '',
				yueicome: '',
				ordersum0: '',
				ordersum1: '',
				ordersum2: '',
				refundMoney: '',
				refundIncome: '',
				refundNum: '',
				pingMoney: '',
				shopSumincome: {},
				sumincomeTg: '',
				incomeTg: '',
				wxincomeTg: '',
				zfbincomeTg: '',
				yueicomeTg: '',
				ordersum0Tg: '',
				ordersum1Tg: '',
				ordersum2Tg: '',
				fenxiaoStat: {},

				numberDrz: 0, //活动 待审核
				numberDts: 0, //个人实名认证 待审核
				numberDrrz: 0, //达人实名认证 待审核
				numberQsh: 0, //群组 待审核
				numberTgsp: 0, //团购商品 待审核
				numberDtgl: 0, //动态 待审核
				numberTxdsh: 0, //提现 待审核
				numberTs: 0, //投诉 待审核
				numberZx: 0, //注销 待审核
				totalEdMoney: 0,
				totalMoney: 0,
				totalIngMoney: 0,
				auditEd: 0,
				auditIng: 0,
				auditOut: 0,
				totalCount: 0,
				disanfangData: {},

			}
		},
		filters: {
			numFilter(value) {
				let realVal = ''
				if (!isNaN(value) && value !== '') {
					// 截取当前数据到小数点后两位
					realVal = parseFloat(value).toFixed(2)
				} else {
					realVal = '--'
				}
				return realVal
			}
		},
		mounted() {
			this.userData()
			this._getData() //用户统计
			// this.incomeSelect()//收入

			// this.getUserOrderEcharts();
			// this.getUserIncreaseEcharts()

			setInterval(() => {
				if (this.$cookie.get('numberDrz')) {
					this.numberDrz = this.$cookie.get('numberDrz')
				}
				if (this.$cookie.get('numberDts')) {
					this.numberDts = this.$cookie.get('numberDts')
				}
				if (this.$cookie.get('numberDrrz')) {
					this.numberDrrz = this.$cookie.get('numberDrrz')
				}
				if (this.$cookie.get('numberQsh')) {
					this.numberQsh = this.$cookie.get('numberQsh')
				}
				if (this.$cookie.get('numberTgsp')) {
					this.numberTgsp = this.$cookie.get('numberTgsp')
				}
				if (this.$cookie.get('numberDtgl')) {
					this.numberDtgl = this.$cookie.get('numberDtgl')
				}
				if (this.$cookie.get('numberTxdsh')) {
					this.numberTxdsh = this.$cookie.get('numberTxdsh')
				}
				if (this.$cookie.get('numberTs')) {
					this.numberTs = this.$cookie.get('numberTs')
				}
				if (this.$cookie.get('numberZx')) {
					this.numberZx = this.$cookie.get('numberZx')
				}



			}, 1000)
		},
		methods: {
			// 详情跳转
			updates(row) {
				this.$router.push({
					path: '/userDetail',
					query: {
						userId: row.userId
					}
				})
			},
			updates1(userId) {
				this.$router.push({
					path: '/userDetail',
					query: {
						userId: userId
					}
				})
			},
			updates2(row) {
				this.$router.push({
					path: '/userDetail',
					query: {
						userId: row.userId2
					}
				})
			},

			// 用户分析选择日期
			animeDat() {
				this._getData()
			},
			// 订单分析选择日期
			animeOrder() {
				this.userData()
				this.rechSelect()
				this.dongtaiSelectTg()
				
			},
			// 订单分析年月日
			orderfenxi(value) {
				let vanumber = value
				if (vanumber === 1) {
					this.flag = 1
					
					this.userData()
					this.rechSelect()
					this.dongtaiSelectTg()
					
				}
				if (vanumber === 2) {
					this.flag = 2
					this.userData()
					this.rechSelect()
					this.dongtaiSelectTg()
				}
				if (vanumber === 3) {
					this.flag = 3
					this.userData()
					this.rechSelect()
					this.dongtaiSelectTg()
					
				}
			},
			// Tabs点击事件
			handleClick(tab, event) {
				if (tab._props.label == '用户分析') {
					this.info.stockDate = this.getNowTime()
					this.userData()

				}
				if (tab._props.label == '支付统计') {
					this.info.stockDate = this.getNowTime()
					this.rechSelect()
				}
			
			
				if (tab._props.label == '动态统计') {
					this.info.stockDate = this.getNowTime()
					this.dongtaiSelectTg()
				}
				if (tab._props.label == '第三方订单统计') {
					this.disanfangSelect()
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
				var defaultDate = `${year}-${month}-${date}`;
				return defaultDate;
				this.$set(this.info, "stockDate", defaultDate);
			},
			// 用户统计
			_getData() {
				this.$http({
					url: this.$http.adornUrl('user/homeMessage'),
					method: 'get',
					params: this.$http.adornParams({})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						let returnData = data.data;
						this.tableData = returnData
					}

				})
			},
		
			// 收益收入分析
			colonel() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('orderTaking/incomeAnalysis'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'time': this.info.stockDate,
						'flag': this.flag,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					if (data.code == 0) {
						let returnData = data.data
						this.tableData2 = returnData
					}
				})
			},
			// 用户分析
			userData(platform, type) {
				this.$http({
					url: this.$http.adornUrl('user/userPlatform'),
					method: 'get',
					params: this.$http.adornParams({
						'data': this.info.stockDate,
						'type': this.flag,
					})
				}).then(({
					data
				}) => {
					let returnData = data.data;
					this.userStat = returnData

				})
			},
			// 支付统计
			rechSelect() {
				this.$http({
					url: this.$http.adornUrl('cash/payMoney'),
					method: 'get',
					params: this.$http.adornParams({
						'time': this.info.stockDate,
						'flag': this.flag
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						let returnData = data.data
						this.rechgeData = returnData
					}
				})
			},
			// 收益统计
			shouyiSelect() {
				this.$http({
					url: this.$http.adornUrl('orders/selectMoneyCount'),
					method: 'get',
					params: this.$http.adornParams({
						'time': this.info.stockDate,
						'flag': this.flag
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						let returnData = data.data
						this.shouyiData = returnData
					}
				})
			},
			// 图表···········
			//订单折线图
			getUserOrderEcharts(startTime, endTime) {
				this.tableDataLoading1 = true
				var times = this.info.stockDate.slice(0, 10)
				if (startTime) {
					var startTime = startTime
					var endTime = endTime
				} else {
					// var now = Date.parse(new Date())
					// var oldD = new Date(now)
					// // var year = oldD.getFullYear(); //得到年份
					// var year = this.info2.stockDate
					// // this.selectYear = year
					var now = Date.parse(new Date())
					// var choiceDate = (new Date(now)).getTime() / 1000;
					var choiceDate = Date.parse(new Date())
					var one = 6 * 24 * 3600 * 1000
					// 当前日期 - one = 7天之前
					var minTime = choiceDate - one
					var oldD = new Date(minTime)
					var year = oldD.getFullYear(); //得到年份
					var month = oldD.getMonth(); //得到月份
					var date = oldD.getDate(); //得到日期
					var hh = oldD.getHours() < 10 ? "0" + oldD.getHours() : oldD.getHours();
					var mm = oldD.getMinutes() < 10 ? "0" + oldD.getMinutes() : oldD.getMinutes();
					var ss = oldD.getSeconds() < 10 ? "0" + oldD.getSeconds() : oldD.getSeconds();
					month = month + 1;
					month = month.toString().padStart(2, "0");
					date = date.toString().padStart(2, "0");
					var defaultDate = `${year}-${month}-${date}`;

					var startTime = defaultDate
					var endTime = times
					this.selectYear = [startTime, endTime]
				}

				this.$http({
					url: this.$http.adornUrl('activity/selectActivityCountStatisticsByYear'),
					method: 'get',
					params: this.$http.adornParams({
						// 'time': year ? year : '',
						'startTime': startTime ? startTime : '',
						'endTime': endTime ? endTime : ''
					})
				}).then(({
					data
				}) => {
					if (data && data.code == 0) {
						this.orderEcharts = data.data
						//使用数据初始化图表
						this.setEcharts()
						this.tableDataLoading1 = false
					}
					// this.dataInfo = data.data
				})
			},
			//用户增长折线图
			getUserIncreaseEcharts(startTime, endTime) {
				this.tableDataLoading2 = true
				var times = this.info.stockDate.slice(0, 10)
				console.log('times', times)
				if (startTime) {
					var startTime = startTime
					var endTime = endTime
				} else {
					var now = Date.parse(new Date())
					// var choiceDate = (new Date(now)).getTime() / 1000;
					var choiceDate = Date.parse(new Date())
					var one = 6 * 24 * 3600 * 1000
					// 当前日期 - one = 7天之前
					var minTime = choiceDate - one
					var oldD = new Date(minTime)
					var year = oldD.getFullYear(); //得到年份
					var month = oldD.getMonth(); //得到月份
					var date = oldD.getDate(); //得到日期
					var hh = oldD.getHours() < 10 ? "0" + oldD.getHours() : oldD.getHours();
					var mm = oldD.getMinutes() < 10 ? "0" + oldD.getMinutes() : oldD.getMinutes();
					var ss = oldD.getSeconds() < 10 ? "0" + oldD.getSeconds() : oldD.getSeconds();
					month = month + 1;
					month = month.toString().padStart(2, "0");
					date = date.toString().padStart(2, "0");
					var defaultDate = `${year}-${month}-${date}`;

					var startTime = defaultDate
					var endTime = times
					this.selectDayDate = [startTime, endTime]
				}
				this.$http({
					url: this.$http.adornUrl('activity/selectActivityApplyCountStatisticsByYear'),
					method: 'get',
					params: this.$http.adornParams({
						'startTime': startTime ? startTime : '',
						'endTime': endTime ? endTime : ''
					})
				}).then(({
					data
				}) => {
					if (data && data.code == 0) {
						this.increaseEcharts = data.data
						//使用数据初始化图表
						this.setEcharts2()
						this.tableDataLoading2 = false
					}
					// this.dataInfo = data.data
				})
			},
			//使用数据初始化图表
			setEcharts() {
				echarts.use([
					ToolboxComponent,
					TooltipComponent,
					GridComponent,
					LegendComponent,
					LineChart,
					CanvasRenderer,
					UniversalTransition
				]);

				var chartDom = document.getElementById('Chart1');
				var myChart = echarts.init(chartDom);
				var option;

				option = {
					tooltip: {
						trigger: 'axis'
					},
					legend: {
						data: ['订单总量', '报名中', '进行中', '已结束', '已签到', '已取消'],
						top: '5%'
					},
					grid: {
						left: '3%',
						right: '4%',
						bottom: '3%',
						containLabel: true
					},
					toolbox: {
						top: '3%',
						feature: {
							saveAsImage: {},

						}
					},
					xAxis: {
						type: 'category',
						boundaryGap: false,
						data: this.orderEcharts.year
					},
					yAxis: {
						type: 'value'
					},
					series: [{
							name: '订单总量',
							type: 'line',
							stack: 'Total',
							data: this.orderEcharts.activityCountList
						},
						{
							name: '报名中',
							type: 'line',
							stack: 'Total',
							data: this.orderEcharts.activityBMZCountList
						},
						{
							name: '进行中',
							type: 'line',
							stack: 'Total',
							data: this.orderEcharts.activityJXZCountList
						},
						{
							name: '已结束',
							type: 'line',
							stack: 'Total',
							data: this.orderEcharts.activityYJZCountList
						},
						{
							name: '已签到',
							type: 'line',
							stack: 'Total',
							data: this.orderEcharts.activityYQDCountList
						},
						{
							name: '已取消',
							type: 'line',
							stack: 'Total',
							data: this.orderEcharts.activityYQXCountList
						},
					]
				};

				option && myChart.setOption(option);
			},
			//使用数据初始化图表
			setEcharts2() {
				echarts.use([
					ToolboxComponent,
					TooltipComponent,
					GridComponent,
					LegendComponent,
					LineChart,
					CanvasRenderer,
					UniversalTransition
				]);
				var chartDom = document.getElementById('Chart2');
				var myChart = echarts.init(chartDom);
				var option;

				option = {
					tooltip: {
						trigger: 'axis'
					},
					legend: {
						data: ['报名总量', '已报名', '已结束', '已签到', '已取消'],
						top: '5%'
					},
					grid: {
						left: '3%',
						right: '4%',
						bottom: '3%',
						containLabel: true
					},
					toolbox: {
						top: '3%',
						feature: {
							saveAsImage: {},

						}
					},
					xAxis: {
						type: 'category',
						boundaryGap: false,
						data: this.increaseEcharts.year
					},
					yAxis: {
						type: 'value'
					},
					series: [{
							name: '报名总量',
							type: 'line',
							stack: 'Total',
							data: this.increaseEcharts.activityApplyCountList
						},
						{
							name: '已报名',
							type: 'line',
							stack: 'Total',
							data: this.increaseEcharts.activityApplyBMZCountList
						},

						{
							name: '已结束',
							type: 'line',
							stack: 'Total',
							data: this.increaseEcharts.activityApplyYJZCountList
						},
						{
							name: '已签到',
							type: 'line',
							stack: 'Total',
							data: this.increaseEcharts.activityApplyYQDCountList
						},
						{
							name: '已取消',
							type: 'line',
							stack: 'Total',
							data: this.increaseEcharts.activityApplyYQXCountList
						},
					]
				};

				option && myChart.setOption(option);
			},
			//根据年份筛选
			selectYears(e) {
				console.log(e, '`````````', this.info.stockDate)
				if (e == null) {
					this.getUserOrderEcharts()
				} else {
					// var now = new Date();
					// // var year = now.getFullYear(); //得到年份
					// var year = this.info2.stockDate
					// let startTime = (new Date(e)).getTime() / 1000;
					// this.getUserOrderEcharts(year)
					var now = new Date(e[0]);
					var year = now.getFullYear(); //得到年份
					var month = now.getMonth(); //得到月份
					var date = now.getDate(); //得到日期
					var hh = now.getHours() < 10 ? "0" + now.getHours() : now.getHours();
					var mm = now.getMinutes() < 10 ? "0" + now.getMinutes() : now.getMinutes();
					var ss = now.getSeconds() < 10 ? "0" + now.getSeconds() : now.getSeconds();
					month = month + 1;
					month = month.toString().padStart(2, "0");
					date = date.toString().padStart(2, "0");
					// var defaultDate = `${year}-${month}-${date} ${hh}:${mm}:${ss}`;
					var defaultDate = `${year}-${month}-${date}`;

					var now1 = new Date(e[1]);
					var year1 = now1.getFullYear(); //得到年份
					var month1 = now1.getMonth(); //得到月份
					var date1 = now1.getDate(); //得到日期
					var hh1 = now1.getHours() < 10 ? "0" + now1.getHours() : now1.getHours();
					var mm1 = now1.getMinutes() < 10 ? "0" + now1.getMinutes() : now1.getMinutes();
					var ss1 = now1.getSeconds() < 10 ? "0" + now1.getSeconds() : now1.getSeconds();
					month1 = month + 1;
					month1 = month.toString().padStart(2, "0");
					date1 = date1.toString().padStart(2, "0");
					var defaultDate1 = `${year1}-${month1}-${date1}`;

					let startTime = defaultDate
					let endTime = defaultDate1
					console.log(startTime, '`````````', endTime)
					this.getUserOrderEcharts(startTime, endTime)
				}
			},
			//根据日期区间筛选
			selectTime(e) {
				console.log(e)
				if (e == null) {
					this.getUserIncreaseEcharts()
				} else {
					var now = new Date(e[0]);
					var year = now.getFullYear(); //得到年份
					var month = now.getMonth(); //得到月份
					var date = now.getDate(); //得到日期
					var hh = now.getHours() < 10 ? "0" + now.getHours() : now.getHours();
					var mm = now.getMinutes() < 10 ? "0" + now.getMinutes() : now.getMinutes();
					var ss = now.getSeconds() < 10 ? "0" + now.getSeconds() : now.getSeconds();
					month = month + 1;
					month = month.toString().padStart(2, "0");
					date = date.toString().padStart(2, "0");
					// var defaultDate = `${year}-${month}-${date} ${hh}:${mm}:${ss}`;
					var defaultDate = `${year}-${month}-${date}`;

					var now1 = new Date(e[1]);
					var year1 = now1.getFullYear(); //得到年份
					var month1 = now1.getMonth(); //得到月份
					var date1 = now1.getDate(); //得到日期
					var hh1 = now1.getHours() < 10 ? "0" + now1.getHours() : now1.getHours();
					var mm1 = now1.getMinutes() < 10 ? "0" + now1.getMinutes() : now1.getMinutes();
					var ss1 = now1.getSeconds() < 10 ? "0" + now1.getSeconds() : now1.getSeconds();
					month1 = month + 1;
					month1 = month.toString().padStart(2, "0");
					date1 = date1.toString().padStart(2, "0");
					var defaultDate1 = `${year1}-${month1}-${date1}`;

					let startTime = defaultDate
					let endTime = defaultDate1

					// let startTime = (new Date(e[0])).getTime() / 1000;
					// let endTime = (new Date(e[1])).getTime() / 1000;
					this.getUserIncreaseEcharts(startTime, endTime)
				}
			},
			// ················
			// 收入金额统计
			moneySelect() {
				let page = this.page - 1
				var flagA = 3
				if (this.flag == 1) {
					flagA = 3
				}
				if (this.flag == 2) {
					flagA = 2
				}
				if (this.flag == 3) {
					flagA = 1
				}
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('orders/income'),
					method: 'get',
					params: this.$http.adornParams({
						'data': this.info.stockDate,
						'way': flagA,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.sumincome = returnData.sum0
					this.income = returnData.sum1
					this.wxincome = returnData.pay1
					this.zfbincome = returnData.pay2
					this.yueicome = returnData.pay3
				})
			},
			// 订单成交量统计
			orderSelect() {
				let page = this.page - 1
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('orders/statistical'),
					method: 'get',
					params: this.$http.adornParams({
						'data': this.info.stockDate,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.ordersum0 = returnData.sum0
					this.ordersum1 = returnData.sum1
					this.ordersum2 = returnData.sum2

				})
			},
			// 商家统计
			shopSelect() {
				let page = this.page - 1

				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('admin/scShop/selectShopCount'),
					method: 'get',
					params: this.$http.adornParams({
						'time': this.info.stockDate,
						'flag': this.flag
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.shopSumincome = returnData
				})
			},
			// 团购收入金额统计
			moneySelectTg() {
				var flagA = 3
				if (this.flag == 1) {
					flagA = 3
				}
				if (this.flag == 2) {
					flagA = 2
				}
				if (this.flag == 3) {
					flagA = 1
				}
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('groupOrders/income'),
					method: 'get',
					params: this.$http.adornParams({
						'data': this.info.stockDate,
						'way': flagA
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.sumincomeTg = returnData.sum0.toFixed(2)
					this.incomeTg = returnData.sum1.toFixed(2)
					this.wxincomeTg = returnData.pay1.toFixed(2)
					this.zfbincomeTg = returnData.pay2.toFixed(2)
					this.yueicomeTg = returnData.pay3.toFixed(2)
				})
			},
			// 团购订单成交量统计
			orderSelectTg() {
				let page = this.page - 1
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('groupOrders/statistical'),
					method: 'get',
					params: this.$http.adornParams({
						'data': this.info.stockDate,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.ordersum0Tg = returnData.sum0
					this.ordersum1Tg = returnData.sum1
					this.ordersum2Tg = returnData.sum2

				})
			},
			// 待审核跳转
			btnDsh(index) {
				if (index == 1) {
					this.$router.replace({
						name: 'locality',
						query: {
							status: 7
						}
					})
				}
				if (index == 2) {
					this.$router.replace({
						name: 'autonym',
						query: {
							status: 0
						}
					})
				}
				if (index == 3) {
					this.$router.replace({
						name: 'autonymDr',
						query: {
							status: 0
						}
					})
				}
				if (index == 4) {
					this.$router.replace({
						name: 'groupChat',
						query: {
							status: 0
						}
					})
				}
				if (index == 5) {
					this.$router.replace({
						name: 'shopAdminTg',
						query: {
							status: 3
						}
					})
				}
				if (index == 6) {
					this.$router.replace({
						name: 'dynamic',
						query: {
							status: 1
						}
					})
				}

				if (index == 7) {
					this.$router.replace({
						name: 'financeList',
						query: {
							status: 0
						}
					})
				}
				if (index == 8) {
					this.$router.replace({
						name: 'message',
						query: {
							status: 0
						}
					})
				}
				if (index == 9) {
					this.$router.replace({
						name: 'messageZx',
						query: {
							status: 0
						}
					})
				}



			},
			// 群付费统计
			qunfufeiSelectTg() {
				var flagA = 1
				if (this.flag == 1) {
					flagA = 1
				}
				if (this.flag == 2) {
					flagA = 2
				}
				if (this.flag == 3) {
					flagA = 3
				}
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('groupInfo/groupMoney'),
					method: 'post',
					data: this.$http.adornData({
						'date': this.info.stockDate,
						'way': flagA
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;

					this.totalIngMoney = returnData.totalIngMoney.toFixed(2)
					this.totalMoney = returnData.totalMoney.toFixed(2)
					this.totalEdMoney = returnData.totalEdMoney.toFixed(2)

				})
			},
			// 动态统计
			dongtaiSelectTg() {
				var flagA = 1
				if (this.flag == 1) {
					flagA = 1
				}
				if (this.flag == 2) {
					flagA = 2
				}
				if (this.flag == 3) {
					flagA = 3
				}
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('gambit/talkMap'),
					method: 'post',
					data: this.$http.adornData({
						'date': this.info.stockDate,
						'way': flagA
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.totalCount = returnData.totalCount
					this.auditEd = returnData.auditEd
					this.auditIng = returnData.auditIng
					this.auditOut = returnData.auditOut
				})
			},
			// 第三方订单统计
			disanfangSelect() {
				this.$http({
					url: this.$http.adornUrl('jtk/selectJktOrdersCount'),
					method: 'get',
					params: this.$http.adornParams({
						'time': this.info.stockDate,
						'flag': this.flag
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						let returnData = data.data
						this.disanfangData = returnData
					}
				})
			},
		}
	}
</script>

<style scoped>
	.nf-dc-page {
		overflow-x: hidden;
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
		background: var(--nf-card-bg);
		border: 1px solid var(--nf-border);
		border-radius: 8px;
		padding: 16px;
		box-shadow: var(--nf-shadow-card);
	}

	.nf-kpi-card__label {
		font-size: 13px;
		color: var(--nf-text-secondary);
		margin-bottom: 8px;
		line-height: 1.4;
	}

	.nf-kpi-card__value {
		font-size: 22px;
		font-weight: 600;
		color: var(--nf-brand);
		line-height: 1.3;
	}

	.nf-kpi-card__unit {
		font-size: 13px;
		font-weight: 400;
		color: var(--nf-text-secondary);
		margin-left: 4px;
	}

	.nf-dc-detail-card {
		background: var(--nf-card-bg);
		border: 1px solid var(--nf-border);
		border-radius: 8px;
		padding: 0 16px 16px;
		box-shadow: var(--nf-shadow-card);
	}

	.nf-dc-tabs {
		margin: 0;
	}

	.nf-dc-tabs >>> .el-tabs__header {
		margin-bottom: 0;
	}

	.nf-dc-tabs >>> .el-tabs__nav-wrap::after {
		height: 1px;
		background-color: var(--nf-border);
	}

	.nf-dc-tabs >>> .el-tabs__active-bar {
		display: none;
	}

	.nf-dc-tabs >>> .el-tabs__item {
		height: 44px;
		line-height: 44px;
		padding: 0 18px;
		font-size: 14px;
		font-weight: 500;
		color: var(--nf-text-secondary);
		transition: color 0.2s;
	}

	.nf-dc-tabs >>> .el-tabs__item:hover {
		color: var(--nf-brand);
		background: transparent;
	}

	.nf-dc-tabs >>> .el-tabs__item.is-active {
		color: var(--nf-brand);
		font-weight: 600;
		position: relative;
		background: transparent;
	}

	.nf-dc-tabs >>> .el-tabs__item.is-active::after {
		content: "";
		position: absolute;
		left: 18px;
		right: 18px;
		bottom: 0;
		height: 2px;
		background: var(--nf-brand);
		border-radius: 2px;
	}

	.nf-detail-grid {
		display: grid;
		grid-template-columns: repeat(2, 1fr);
		gap: 12px;
		padding-top: 16px;
	}

	.nf-detail-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 12px 16px;
		background: var(--nf-sidebar-bg-alt);
		border: 1px solid var(--nf-border);
		border-radius: 6px;
		min-width: 0;
	}

	.nf-detail-item__label {
		font-size: 13px;
		color: var(--nf-text-regular);
		flex: 1;
		min-width: 0;
		padding-right: 12px;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.nf-detail-item__value {
		font-size: 16px;
		font-weight: 600;
		color: var(--nf-brand);
		flex-shrink: 0;
		white-space: nowrap;
	}

	.nf-detail-item__value em {
		font-style: normal;
		font-size: 12px;
		font-weight: 400;
		color: var(--nf-text-secondary);
		margin-left: 2px;
	}

	.nf-detail-item__value.is-alert {
		color: #f56c6c;
		cursor: pointer;
	}

	.nf-detail-item__value.is-alert:hover {
		color: #f78989;
	}

	.Chart1 {
		width: 100%;
		height: 300px;
	}
</style>