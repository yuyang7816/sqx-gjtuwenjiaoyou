<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">财务中心</span>
			<h2 class="nf-page-hero__title">财务管理</h2>
			<p class="nf-page-hero__desc">管理用户提现、支付统计与支付记录，支持筛选查询、批量转账、导出及退款操作</p>
		</div>

		<div class="nf-filter-card" v-if="activeName === 'first'">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="phoneSelect">
				<el-form-item label="用户昵称">
					<el-input class="nf-filter-input" @keydown.enter.native="phoneSelect" clearable placeholder="请输入用户昵称"
						v-model="userNameT"></el-input>
				</el-form-item>
				<el-form-item label="手机号">
					<el-input class="nf-filter-input" @keydown.enter.native="phoneSelect" clearable placeholder="请输入手机号"
						v-model="phoneT"></el-input>
				</el-form-item>
				<el-form-item label="订单号">
					<el-input class="nf-filter-input" @keydown.enter.native="phoneSelect" clearable placeholder="请输入订单号"
						v-model="orderNumberT"></el-input>
				</el-form-item>
				<el-form-item label="状态">
					<el-select v-model="state1" placeholder="请选择状态" class="nf-filter-select" @change="phoneSelect(state)">
						<el-option v-for="item in states1" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="开始时间">
					<el-date-picker class="nf-filter-date" v-model="startTime" align="right"
						type="datetime" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间">
					</el-date-picker>
				</el-form-item>
				<el-form-item label="截止时间">
					<el-date-picker class="nf-filter-date" v-model="endTime" align="right"
						type="datetime" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择截止时间">
					</el-date-picker>
				</el-form-item>
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-search" @click="phoneSelect">查询</el-button>
					<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans2">重置</el-button>
					<el-button size="mini" type="warning" icon="el-icon-download" @click="exportBtn">导出Excel</el-button>
					<el-button size="mini" type="primary" icon="el-icon-s-promotion"
						@click="transferClcik()" :disabled="checkBoxData.length <= 0 || !isAuth('financeList:transfer')">
						批量转账
					</el-button>
					<el-button size="mini" type="primary" icon="el-icon-s-promotion"
						@click="transferClcikXx()" :disabled="checkBoxData.length <= 0 || !isAuth('financeList:transfer')">
						批量线下转账
					</el-button>
				</el-form-item>
			</el-form>
			<div class="nf-tip nf-tip--danger">* 线下转账提示：支付宝线下转账成功核对状态后点击线下转账，请一定注意如果线下转账了不要再点击转账，否则造成损失自己承担</div>
			<div class="nf-tip nf-tip--warning">* 导出订单提示：导出订单前请进行时间或者状态等筛选，否则导出订单量过多易出现卡顿或系统崩溃</div>
		</div>

		<div class="nf-filter-card" v-else-if="activeName === 'fourth'">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="timeDate">
				<el-form-item label="状态">
					<el-select v-model="state" placeholder="请选择状态" class="nf-filter-select" @change="selectTrigger()">
						<el-option v-for="item in states" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="用户名称">
					<el-input class="nf-filter-input" @keydown.enter.native="selectTrigger" placeholder="请输入用户名称"
						v-model="userNameT"></el-input>
				</el-form-item>
				<el-form-item label="支付订单号">
					<el-input class="nf-filter-input" @keydown.enter.native="selectTrigger" placeholder="请输入支付订单号"
						v-model="orderIdT"></el-input>
				</el-form-item>
				<el-form-item label="支付类型">
					<el-select v-model="typeT" placeholder="请选择支付类型" class="nf-filter-select" @change="selectTrigger()">
						<el-option v-for="item in typeList" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="支付方式">
					<el-select v-model="classifyT" placeholder="请选择支付方式" class="nf-filter-select" @change="selectTrigger()">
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
					<el-button size="mini" type="primary" icon="el-icon-search" @click="timeDate">查询</el-button>
					<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="clearTrigger">重置</el-button>
				</el-form-item>
			</el-form>
		</div>

		<div class="nf-filter-card" v-else-if="activeName === 'third' || activeName === 'sixth'">
			<div class="nf-filter-card__head">
				<i class="el-icon-date"></i>
				<span>时间筛选</span>
			</div>
			<el-form :inline="true" class="nf-filter-form">
				<el-form-item label="查询维度">
					<el-select v-model="flag" class="nf-filter-select"
						@change="activeName === 'third' ? animeDat2($event) : animeDat3($event)">
						<el-option v-for="item in flags" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="开始时间">
					<el-date-picker class="nf-filter-date" v-model="info1.stockDate1" align="right"
						type="date" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间"
						@change="activeName === 'third' ? animeSelect2() : animeSelect3()">
					</el-date-picker>
				</el-form-item>
			</el-form>
		</div>

		<el-tabs v-model="activeName" @tab-click="handleClick" class="nf-tabs-bar">
			<el-tab-pane label="提现管理" name="first">
				<div class="nf-table-card">
			<el-table @selection-change="changeFun" v-loading="tableDataLoading" :data="tableData">
				<el-table-column type="selection">
				</el-table-column>
				<el-table-column fixed prop="id" label="编号" width="80">
				</el-table-column>
				<el-table-column prop="userName" label="用户昵称" width="150">
					<template slot-scope="scope">
						<span class="nf-text-accent nf-link"
							@click="updates(scope.row)">{{scope.row.userName ? scope.row.userName : '未绑定'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="phone" label="电话" width="150">
				</el-table-column>
				<!-- <el-table-column prop="zhifubao" label="支付宝账号" width="150">
					<template slot-scope="scope">
						<span style="color: #4f9dec;cursor: pointer;"
							@click="updates(scope.row)">{{scope.row.zhifubao ? scope.row.zhifubao : '暂无'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="zhifubaoName" label="支付宝名称" width="100">
					<template slot-scope="scope">
						<span>{{scope.row.zhifubaoName ? scope.row.zhifubaoName : '暂无'}}</span>
					</template>
				</el-table-column> -->
				<!-- <el-table-column prop="cardFront" label="收款二维码" width="150">
					<template slot-scope="scope">
						<div v-if="scope.row.wxImg == null || scope.row.wxImg == ''">
							暂无图片
						</div>
						<div v-if="scope.row.wxImg" style="display:flex;flex-wrap: wrap;">
							<el-popover placement="top-start" title="" trigger="hover">
								<img style="width: 50px; height: 50px" :src="scope.row.wxImg" alt="" slot="reference">
								<img style="width: 200px; height: 200px" :src="scope.row.wxImg" alt="">
							</el-popover>
						</div>
					</template>
				</el-table-column> -->

				<el-table-column prop="orderNumber" label="订单号" width="150">
				</el-table-column>
				<el-table-column prop="recipient" label="姓名" width="100">
				</el-table-column>
				<el-table-column prop="bankNumber" label="银行号号" width="150">
				</el-table-column>
				<el-table-column prop="bankName" label="开户行名称" width="150">
				</el-table-column>
				<el-table-column prop="bankAddress" label="银行分支行" width="150">
				</el-table-column>
				<el-table-column prop="classify" label="提现方式" width="100">
					<template slot-scope="scope">
						<span v-if="scope.row.classify == 1">支付宝</span>
						<span v-else-if="scope.row.classify == 2">微信小程序</span>
						<span v-else-if="scope.row.classify == 3">微信公众号</span>
						<span v-if="scope.row.classify==5 ">银行卡提现</span>
						<span v-else>暂无</span>
					</template>
				</el-table-column>
				<el-table-column prop="money" label="提现金额" width="100">
				</el-table-column>
				<el-table-column prop="state" label="状态" width="100">
					<template slot-scope="scope">
						<span class="nf-text-accent nf-link" v-if="scope.row.state == 0">待转账</span>
						<span v-if="scope.row.state == 1">已转账</span>
						<span v-if="scope.row.state == -1">已拒绝</span>
					</template>
				</el-table-column>
				<el-table-column prop="refund" label="拒绝原因" width="220">
				</el-table-column>
				<el-table-column prop="createAt" label="申请时间" width="170">
				</el-table-column>
				<el-table-column prop="outAt" label="转账/拒绝时间" width="180">
				</el-table-column>
				<el-table-column fixed="right" label="操作" width="150">
					<template slot-scope="scope">
						<el-button size="mini" type="primary"
							:disabled="!isAuth('financeList:transfer') || scope.row.state != 0"
							@click="batch(scope.row)">转账
						</el-button>
						<el-button size="mini" type="primary"
							:disabled="!isAuth('financeList:refund') || scope.row.state != 0"
							@click="refund(scope.row)">拒绝
						</el-button>
						<el-button size="mini" type="primary"
							:disabled="!isAuth('financeList:transfer') || scope.row.state != 0"
							@click="batchXx(scope.row)" style="margin: 5px 0pt;">线下转账
						</el-button>
					</template>
				</el-table-column>
			</el-table>
			<div class="nf-pagination-wrap">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
					layout="total,sizes, prev, pager, next,jumper" :total="totalnum">
				</el-pagination>
			</div>
				</div>
			<!-- 拒绝弹框 -->
			<el-dialog title="拒绝" :visible.sync="dialogFormVisible" center>
				<el-form :model="form">
					<el-form-item label="拒绝原因：" :label-width="formLabelWidth">
						<el-input v-model="form.content" type="textarea" rows="4" placeholder="请输入拒绝原因"
							style="width:65%;"></el-input>
					</el-form-item>
				</el-form>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisible = false">取 消</el-button>
					<el-button type="primary" @click="refundNoticeTo()">确 定</el-button>
				</div>
			</el-dialog>
		</el-tab-pane>
		<!-- <el-tab-pane label="收入统计" name="second">
			<div>
				<el-select v-model="flag" style="width:150px;margin-left: 10px;" @change="animeDat">
					<el-option v-for="item in flags" :key="item.value" :label="item.label" :value="item.value">
					</el-option>
				</el-select>&nbsp;&nbsp;&nbsp;
				<el-date-picker style="width: 200px;margin-left: 10px;" v-model="info1.stockDate1" align="right"
					type="date" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间"
					@change="animeSelect">
				</el-date-picker>
			</div>
			<el-row>
				<el-col :span="6" class="cards">
					<div class="box">
						<div class="box_num">
							<div class="box_color">发布任务支出金额</div>
							<div class="text_color"><span>{{MoneyData.sumPrice ? MoneyData.sumPrice : 0}}</span>元</div>
						</div>
					</div>
				</el-col>
				<el-col :span="6" class="cards">
					<div class="box">
						<div class="box_num">
							<div class="box_color">用户收益</div>
							<div class="text_color">
								<span>{{MoneyData.sumMoneyBySend ? MoneyData.sumMoneyBySend : 0}}</span>元</div>
						</div>
					</div>
				</el-col>
				<el-col :span="6" class="cards">
					<div class="box">
						<div class="box_num">
							<div class="box_color">平台任务收益</div>
							<div class="text_color">
								<span>{{MoneyData.sumMoneyByProfit ? MoneyData.sumMoneyByProfit  : 0}}</span>元</div>
						</div>
					</div>
				</el-col>
			</el-row>
		</el-tab-pane> -->
		<el-tab-pane label="提现统计" name="third">
				<div class="nf-table-card">
					<div class="nf-kpi-grid">
						<div class="nf-kpi-card">
							<div class="nf-kpi-card__label">累计提现金额</div>
							<div class="nf-kpi-card__value">
								<span>{{withdrawData.sumMoney}}</span>
								<span class="nf-kpi-card__unit">元</span>
							</div>
						</div>
						<div class="nf-kpi-card">
							<div class="nf-kpi-card__label">提现次数</div>
							<div class="nf-kpi-card__value">
								<span>{{withdrawData.countMoney}}</span>
								<span class="nf-kpi-card__unit">笔</span>
							</div>
						</div>
						<div class="nf-kpi-card">
							<div class="nf-kpi-card__label">待转账次数</div>
							<div class="nf-kpi-card__value">
								<span>{{withdrawData.stayMoney}}</span>
								<span class="nf-kpi-card__unit">笔</span>
							</div>
						</div>
					</div>
				</div>
		</el-tab-pane>
		<el-tab-pane label="支付统计" name="sixth">
				<div class="nf-table-card">
					<div class="nf-kpi-grid">
						<div class="nf-kpi-card">
							<div class="nf-kpi-card__label">总支付</div>
							<div class="nf-kpi-card__value">
								<span>{{rechgeData.sumMoney ? rechgeData.sumMoney : 0}}</span>
								<span class="nf-kpi-card__unit">元</span>
							</div>
						</div>
						<div class="nf-kpi-card">
							<div class="nf-kpi-card__label">stripe充值金额</div>
							<div class="nf-kpi-card__value">
								<span>{{rechgeData.stripeMoney ? rechgeData.stripeMoney : 0}}</span>
								<span class="nf-kpi-card__unit">元</span>
							</div>
						</div>
						<div class="nf-kpi-card">
							<div class="nf-kpi-card__label">paypal充值金额</div>
							<div class="nf-kpi-card__value">
								<span>{{rechgeData.paypalMoney ? rechgeData.paypalMoney : 0}}</span>
								<span class="nf-kpi-card__unit">元</span>
							</div>
						</div>
						<div class="nf-kpi-card">
							<div class="nf-kpi-card__label">系统支付</div>
							<div class="nf-kpi-card__value">
								<span>{{rechgeData.xiTongMoney ? rechgeData.xiTongMoney : 0}}</span>
								<span class="nf-kpi-card__unit">元</span>
							</div>
						</div>
						<div class="nf-kpi-card">
							<div class="nf-kpi-card__label">群二维码解锁支付</div>
							<div class="nf-kpi-card__value">
								<span>{{rechgeData.totalGroupMoney ? rechgeData.totalGroupMoney : 0}}</span>
								<span class="nf-kpi-card__unit">元</span>
							</div>
						</div>
						<div class="nf-kpi-card">
							<div class="nf-kpi-card__label">退款金额</div>
							<div class="nf-kpi-card__value">
								<span>{{rechgeData.refundMoney ? rechgeData.refundMoney : 0}}</span>
								<span class="nf-kpi-card__unit">元</span>
							</div>
						</div>
					</div>
				</div>
		</el-tab-pane>
		<el-tab-pane label="支付记录" name="fourth">
				<div class="nf-table-card">
			<el-table v-loading="tableDataLoading" :data="rechargeData.list">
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
						<span class="nf-text-accent" v-if="scope.row.classify == 1">app微信</span>
						<span class="nf-text-accent" v-else-if="scope.row.classify == 2">微信公众号</span>
						<span class="nf-text-accent" v-else-if="scope.row.classify == 3">微信小程序</span>
						<span class="nf-text-accent" v-else-if="scope.row.classify == 4">app支付宝</span>
						<span class="nf-text-accent" v-else-if="scope.row.classify == 5">h5支付宝</span>
						<span class="nf-text-accent" v-else-if="scope.row.classify == 6">零钱</span>
						<span class="nf-text-accent" v-else-if="scope.row.classify == 7">paypal支付</span>
						<span class="nf-text-accent" v-else-if="scope.row.classify == 8">stripe支付</span>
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
				<el-table-column label="操作" width="100">
					<template slot-scope="scope">
						<el-button size="mini" type="primary"
							:disabled="!isAuth('financeList:transfer') || scope.row.state != 1"
							@click="batchTk(scope.row)" style="margin: 5px 0pt;">退款
						</el-button>
					</template>
				</el-table-column>

			</el-table>
			<div class="nf-pagination-wrap">
				<el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
					:page-sizes="[5, 10, 15]" :page-size="limit" :current-page="page"
					layout="total,sizes, prev, pager, next,jumper" :total="rechargeData.totalCount">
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
				page: 1,
				limit: 10,
				balance: -1,
				zhifubao: '',
				tkstatus: -1,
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
				state1: '',
				states1: [{
						label: '全部',
						value: ''
					},

					{
						label: '待转账',
						value: 0
					},
					{
						label: '已转账',
						value: 1
					},
					{
						label: '已拒绝',
						value: -1
					}
				],
				classify: '',
				classifyList1: [{
						label: '全部',
						value: ''
					},
					{
						label: '支付宝',
						value: 1
					},
					{
						label: '微信',
						value: 2
					},
					{
						label: '银行卡提现',
						value: 5
					}
				],
				zhifubaoName: '',
				content: '',
				startTime: '',
				endTime: '',
				cashId: '',
				type: -1,
				totalnum: 0,
				totalnum2: 0,
				sqxTotal: '',
				userTotal: '',
				taunTotal: '',
				relationId: '',
				sumMoneyByTime: '',
				money: '',
				activeName: 'first',
				formLabelWidth: '200px',
				dialogFormVisible: false,
				dialogFormVisible1: false,
				dialogFormVisible2: false,
				tableDataLoading: false,
				tableData: [],
				rechargeData: {},
				rechgeData: {},
				withdrawData: {},
				depositData: [],
				MoneyData: {},
				checkBoxData: [], //多选框选择的值
				flag: 1,
				form: {
					cashId: '',
					content: '',
				},
				form2: {
					id: '',
					money: '',
					createTime: ''
				},
				info: {
					stockDate: this.getNowTime(), //日期
				},
				info1: {
					stockDate1: this.getNowTime1(), //日期
				},
				info2: {
					stockDate2: this.getNowTime2(), //日期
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
				userNameT: '',
				orderIdT: '',
				typeT: '',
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
					},
					{
						label: 'paypal支付',
						value: 7
					},
					{
						label: 'stripe支付',
						value: 8
					},
					
				],
				phoneT: '',
				userNameT: '',
				orderNumberT:'',
				

			}
		},
		methods: {
			// 会员详情跳转
			updates(row) {
				this.$router.push({
					path: '/userDetail',
					query: {
						userId: row.userId
					}
				})
			},
			// 批量转账
			transferClcik(id) {

				var ids = id ? [id] : this.checkBoxData.map(item => {
					return item.id
				})
				for (var i in ids) {
					this.$http({
						url: this.$http.adornUrl(`cash/alipay/${ids[i]}`),
						method: 'post',
						data: this.$http.adornData({})
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.$notify({
								title: '提示',
								duration: 1800,
								message: data.msg,
								type: 'warning'
							})
							return
						}
						if (data.code == 9999) {
							this.$notify({
								title: '提示',
								duration: 1800,
								message: data.msg,
								type: 'error'
							})
							return
						}
					})
				}
			},
			// 批量线下转账
			transferClcikXx(id) {
				var ids = id ? [id] : this.checkBoxData.map(item => {
					return item.id
				})
				console.log('ids', ids)
				this.$confirm(`确定批量线下转账?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('cash/outCash'),
						method: 'post',
						params: this.$http.adornParams({
							'cashOutIds': ids.toString()
						})
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.$notify({
								title: '提示',
								duration: 1800,
								message: '操作成功',
								type: 'warning'
							})
							this.dataSelect()
							return
						} else {
							this.$notify({
								title: '提示',
								duration: 1800,
								message: data.msg,
								type: 'error'
							})
						}
					})
				})
			},
			// 多选
			changeFun(val) {
				this.checkBoxData = val
			},
			//转账
			batch(row) {
				if (row.state == 1) {
					this.$message({
						message: '已转账，请勿重复操作！',
						type: 'error',
						duration: 1500
					})
					return
				}
				this.$confirm(`确定转账?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl(`cash/alipay/${row.id}`),
						method: 'post',
						data: this.$http.adornData({})
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.$message({
								message: data.msg,
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dataSelect()
								}
							})
							return
						}
						if (data.code == 9999) {
							this.$message({
								message: data.msg,
								type: 'error',
								duration: 1500,
								onClose: () => {
									this.dataSelect()
								}
							})
							return
						}
						if (data.code == 500) {
							this.$message({
								message: data.msg,
								type: 'error',
								duration: 1500,
								onClose: () => {
									this.dataSelect()
								}
							})
							return
						}
					})
				})
			},
			// 拒绝
			refund(row) {
				if (row.state == -1) {
					this.$message({
						message: '已拒绝，请勿重复操作！',
						type: 'error',
						duration: 1500
					})
				} else {
					this.dialogFormVisible = true
					this.form.cashId = row.id
				}
			},
			// 拒绝操作
			refundNoticeTo() {
				if (this.form.content == '') {
					this.$message({
						message: '请输入拒绝原因',
						type: 'error',
						duration: 1500
					})
					return
				}
				this.$http({
					url: this.$http.adornUrl(`cash/refund/${this.form.cashId}/${this.form.content}`),
					method: 'post',
					data: this.$http.adornData({})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.dialogFormVisible = false
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.form.content = ''
								this.dataSelect()
							}
						})
						return
					}
					if (data.code == 500) {
						this.dialogFormVisible = false
						this.$message({
							message: data.msg,
							type: 'error',
							duration: 1500,
							onClose: () => {
								this.form.content = ''
								this.dataSelect()
							}
						})
						return
					}
					if (data.code == -100) {
						this.dialogFormVisible = false
						this.$message({
							message: data.msg,
							type: 'error',
							duration: 1500,
							onClose: () => {
								this.form.content = ''
								this.dataSelect()
							}
						})
						return
					}
				})
			},
			timeDate() {
				this.rechargeSelect()
			},
			// 日期选择
			animeDat(value) {
				let vanumber = value
				if (vanumber === 1) {
					this.flag = 1
					this.incomeSelect()
				}
				if (vanumber === 2) {
					this.flag = 2
					this.incomeSelect()
				}
				if (vanumber === 3) {
					this.flag = 3
					this.incomeSelect()
				}
			},
			// 日期选择2
			animeDat2(value) {
				let vanumber = value
				if (vanumber === 1) {
					this.flag = 1
					this.withdrawSelect()
				}
				if (vanumber === 2) {

					this.flag = 2
					this.withdrawSelect()
				}
				if (vanumber === 3) {
					this.flag = 3
					this.withdrawSelect()
				}
			},
			// 日期选择3
			animeDat3(value) {
				let vanumber = value
				if (vanumber === 1) {
					this.flag = 1
					this.rechSelect()
				}
				if (vanumber === 2) {

					this.flag = 2
					this.rechSelect()
				}
				if (vanumber === 3) {
					this.flag = 3
					this.rechSelect()
				}
			},
			animeSelect() {
				this.incomeSelect()
			},
			animeSelect2() {
				this.withdrawSelect()
			},
			animeSelect3() {
				this.rechSelect()
			},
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
				var defaultDate = `${year}-${month}-${date}`;
				return defaultDate;
				this.$set(this.info, "stockDate", defaultDate);
			},
			getNowTime2() {
				var now = new Date();
				var year = now.getFullYear(); //得到年份
				var month = now.getMonth(); //得到月份
				var date = now.getDate(); //得到日期
				month = month + 1;
				month = month.toString().padStart(2, "0");
				date = date.toString().padStart(2, "0");
				var defaultDate = `${year}-${month}-${date}`;
				return defaultDate;
				this.$set(this.info, "stockDate", defaultDate);
			},
			//处理默认选中当前日期
			getNowTime() {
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
			handleSizeChange(val) {
				this.limit = val
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val
				this.dataSelect()
			},
			handleSizeChange1(val) {
				this.limit = val
				this.rechargeSelect()
			},
			handleCurrentChange1(val) {
				this.page = val
				this.rechargeSelect()
			},
			handleClick(tab, event) {
				this.phoneT = ''
				this.userNameT = ''
				this.orderNumberT = ''
				if (tab._props.label == '提现管理') {
					this.page = 1
					this.limit = 10
					this.dataSelect()
				}
				if (tab._props.label == '收入统计') {
					this.flag = 1
					this.incomeSelect()
				}
				if (tab._props.label == '支付统计') {
					this.flag = 1
					this.rechSelect()
				}
				if (tab._props.label == '提现统计') {
					this.flag = 1
					this.withdrawSelect()
				}
				if (tab._props.label == '支付记录') {
					this.page = 1
					this.limit = 10
					this.rechargeSelect()
				}
			},
			// 查询
			phoneSelect() {
				this.page = 1
				this.dataSelect()
			},
			// 重置
			cleans2() {
				this.zhifubao = ''
				this.zhifubaoName = ''
				this.state1 = ''
				this.classify = ''
				this.page = 1
				this.phoneT = ''
				this.userNameT = ''
				this.orderNumberT = ''
				this.dataSelect()
			},
			// 支付宝账号查询
			//     zfbselect () {
			//       if (this.zhifubao == '') {
			//         this.$notify({
			//           title: '提示',
			//           duration: 1800,
			//           message: '请输入支付宝账号',
			//           type: 'error'
			//         })
			//         return
			//       }
			// this.page = 1
			//       this.tableDataLoading = true
			//       this.$http({
			//         url: this.$http.adornUrl('user/selectPayDetails'),
			//         method: 'get',
			//         params: this.$http.adornParams({
			// 	  'page':this.page,
			// 	  'limit':this.limit,
			// 	  'zhifubao':this.zhifubao
			//   })
			//       }).then(({data}) => {
			//         this.tableDataLoading = false
			//         let returnData = data.data
			//        this.tableData = returnData.list
			//        this.totalnum = returnData.totalCount
			//       })
			//     },
			//     // 支付宝名称
			//     qdselect () {
			//       if (this.zhifubaoName == '') {
			//         this.$notify({
			//           title: '提示',
			//           duration: 1800,
			//           message: '请输入渠道账号',
			//           type: 'error'
			//         })
			//         return
			//       }
			//       this.tableDataLoading = true
			//       this.$http({
			//         url: this.$http.adornUrl('user/selectPayDetails'),
			//         method: 'get',
			//         params: this.$http.adornParams({
			// 	  'page':this.page,
			// 	  'limit':this.limit,
			// 	  'zhifubaoName':this.zhifubaoName
			//   })
			//       }).then(({data}) => {
			//         this.tableDataLoading = false
			//         let returnData = data.data
			//         this.tableData = returnData.list
			//         this.totalnum = returnData.totalCount
			//       })
			//     },
			// 获取数据列表
			dataSelect() {
				this.tableDataLoading = true
				var endTime = this.endTime
				if (this.endTime != '') {
					endTime = this.endTime + " 23:59:59"
				}
				this.$http({
					url: this.$http.adornUrl('cash/selectPayDetails'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'zhifubaoName': this.zhifubaoName,
						'zhifubao': this.zhifubao,
						'classify': this.classify,
						'state': this.state1,
						'startTime': this.startTime,
						'endTime': endTime,
						'userName': this.userNameT,
						'phone': this.phoneT,
						'orderNumber':this.orderNumberT,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.tableData = returnData.list
					this.totalnum = returnData.totalCount
				})
			},
			// 收入统计
			incomeSelect() {
				this.$http({
					url: this.$http.adornUrl('statistical/statisticsIncomeMoney'),
					method: 'get',
					params: this.$http.adornParams({
						'time': this.info1.stockDate1,
						'flag': this.flag
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						let returnData = data.data
						this.MoneyData = returnData
					}
				})
			},
			//支付统计
			rechSelect() {
				this.$http({
					url: this.$http.adornUrl('cash/payMoney'),
					method: 'get',
					params: this.$http.adornParams({
						'time': this.info1.stockDate1,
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
			// 提现统计
			withdrawSelect() {
				this.$http({
					url: this.$http.adornUrl('cash/statisticsCashMoney'),
					method: 'get',
					params: this.$http.adornParams({
						'time': this.info1.stockDate1,
						'flag': this.flag
					})
				}).then(({
					data
				}) => {
					let returnData = data.data
					this.withdrawData = returnData
				})
			},
			selectTrigger() {
				this.page = 1
				this.rechargeSelect()
			},
			clearTrigger() {
				this.page = 1
				this.state = ''
				this.userNameT = ''
				this.orderIdT = ''
				this.typeT = ''
				this.classifyT = ''
				this.startTime = ''
				this.endTime = ''
				this.rechargeSelect()
			},

			// 获取支付记录
			rechargeSelect() {
				if (this.endTime == '') {
					this.endTime = this.info2.stockDate2
				}
				if (this.startTime == '') {
					this.startTime = this.info.stockDate
				}
				this.tableDataLoading = true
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
					this.tableDataLoading = false
					let returnData = data.data
					this.rechargeData = returnData
					this.totalnum2 = returnData.totalCount
				})
			},
			// 线下转账
			batchXx(row) {
				if (row.state == 1) {
					this.$message({
						message: '已转账，请勿重复操作！',
						type: 'error',
						duration: 1500
					})
					return
				}
				this.$confirm(`确定线下转账?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('cash/outCash'),
						method: 'post',
						params: this.$http.adornParams({
							'cashOutIds': row.id
						})
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.$notify({
								title: '提示',
								duration: 1800,
								message: '操作成功',
								type: 'success'
							})
							this.dataSelect()
							return
						} else {
							this.$notify({
								title: '提示',
								duration: 1800,
								message: data.msg,
								type: 'error'
							})
						}
					})
				})
			},
			// 导出
			exportBtn() {
				// if (this.endTime == '') {
				// 	this.endTime = this.info.stockDate
				// }
				// if (this.startTime == '') {
				// 	this.startTime = this.info2.stockDate2
				// }
				var endTime = this.endTime
				if (this.endTime != '') {
					endTime = this.endTime + " 23:59:59"
				}
				this.$http({
					url: this.$http.adornUrl('cash/excelPayDetails'),
					method: 'get',
					responseType: 'blob',
					params: this.$http.adornParams({
						// 'page': page,
						// 'size': this.size,
						'zhifubaoName': this.zhifubaoName,
						'zhifubao': this.zhifubao,
						'classify': this.classify,
						'state': this.state1,
						'cashType': this.cashType,
						'startTime': this.startTime,
						'endTime': endTime
					})
				}).then(({
					data
				}) => {
					let blob = new Blob([data], {
						type: 'application/vnd.ms-excel,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
					})
					if (window.navigator.msSaveOrOpenBlob) {
						navigator.msSaveBlob(blob)
					} else {
						let url = window.URL.createObjectURL(blob)
						let elink = document.createElement('a')
						elink.download = '财务列表.xlsx'
						elink.style.display = 'none'
						elink.href = url
						document.body.appendChild(elink)
						elink.click()
						document.body.removeChild(elink)
					}
				})
			},
			// 退款
			batchTk(row) {
				if (row.classify == 1 || row.classify == 2 || row.classify == 3) {
					this.$confirm(`确定要进行退款操作?`, '提示', {
						confirmButtonText: '确定',
						cancelButtonText: '取消',
						type: 'warning'
					}).then(() => {
						this.$http({
							url: this.$http.adornUrl('app/wxPay/refundMoney'),
							method: 'post',
							params: this.$http.adornParams({
								'payMoney': row.money,
								'ordersNo': row.orderId,
								'payWay': row.classify
							})
						}).then(({
							data
						}) => {
							if (data.code == 0) {
								this.$notify({
									title: '提示',
									duration: 1800,
									message: '操作成功',
									type: 'success'
								})
								this.rechargeSelect()
								return
							} else {
								this.$notify({
									title: '提示',
									duration: 1800,
									message: data.msg,
									type: 'error'
								})
							}
						})
					})
				} else if (row.classify == 4 || row.classify == 5) {
					this.$confirm(`确定要进行退款操作?`, '提示', {
						confirmButtonText: '确定',
						cancelButtonText: '取消',
						type: 'warning'
					}).then(() => {
						this.$http({
							url: this.$http.adornUrl('app/aliPay/refundMoney'),
							method: 'post',
							params: this.$http.adornParams({
								'payMoney': row.money,
								'ordersNo': row.orderId,
								'tradeNo': row.tradeNo
							})
						}).then(({
							data
						}) => {
							if (data.alipay_trade_refund_response.code == 10000) {
								this.$notify({
									title: '提示',
									duration: 1800,
									message: '操作成功',
									type: 'success'
								})
								this.rechargeSelect()
								return
							} else {
								this.$notify({
									title: '提示',
									duration: 1800,
									message: data.msg,
									type: 'error'
								})
							}
						})
					})
				}

			},
			dataSelect1() {
				if (this.$route.query.status == 0) {
					this.state1 = Number(this.$route.query.status)
				} else {
					this.state1 = ''
				}
				this.dataSelect()
			},
		},
		mounted() {
			if (this.$route.query.status == 0) {
				this.state1 = Number(this.$route.query.status)
			} else {
				this.state1 = ''
			}
			this.dataSelect()
		},
		watch: {
			'$route': 'dataSelect1'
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

	.nf-tip {
		font-size: 12px;
		line-height: 1.5;
		margin-top: 8px;
	}

	.nf-tip--danger {
		color: #f56c6c;
	}

	.nf-tip--warning {
		color: #e6a23c;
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

	.nf-kpi-grid {
		display: grid;
		grid-template-columns: repeat(4, 1fr);
		gap: 12px;
	}

	.nf-kpi-card {
		background: var(--nf-sidebar-bg-alt, #F7F8FA);
		border: 1px solid var(--nf-border, #E8EAED);
		border-radius: 8px;
		padding: 16px;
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