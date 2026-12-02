<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<a href="#" class="nf-page-hero__back" @click.prevent="prev">
				<icon-svg name="jiantou" class="nf-page-hero__back-icon"></icon-svg>
				返回
			</a>
			<span class="nf-page-hero__badge">用户管理</span>
			<h2 class="nf-page-hero__title">用户详情</h2>
			<p class="nf-page-hero__desc">查看与管理用户基础资料、财务明细、社交记录及操作日志，支持多维度 Tab 切换浏览</p>
		</div>

		<el-tabs v-model="activeName" @tab-click="handleClick" class="nf-tabs-bar">
			<el-tab-pane label="用户详情" name="first">
				<div class="nf-table-card">
					<div class="nf-kpi-grid">
						<div class="nf-kpi-card">
							<div class="nf-kpi-card__label">本月接单数量</div>
							<div class="nf-kpi-card__value">
								<span>{{ tablenum.takeOrdersCount ? tablenum.takeOrdersCount : '0' }}</span>
								<span class="nf-kpi-card__unit">笔</span>
							</div>
						</div>
						<div class="nf-kpi-card">
							<div class="nf-kpi-card__label">本月支付金额</div>
							<div class="nf-kpi-card__value">
								<span>{{ tablemoney.consume ? tablemoney.consume : '0' }}</span>
								<span class="nf-kpi-card__unit">元</span>
							</div>
						</div>
						<div class="nf-kpi-card">
							<div class="nf-kpi-card__label">本月邀请数量</div>
							<div class="nf-kpi-card__value">
								<span>{{ tablemoney.count ? tablemoney.count : '0' }}</span>
								<span class="nf-kpi-card__unit">人</span>
							</div>
						</div>
						<div class="nf-kpi-card">
							<div class="nf-kpi-card__label">本月订单数量</div>
							<div class="nf-kpi-card__value">
								<span>{{ tablemoney.myOrdersCount ? tablemoney.myOrdersCount : '0' }}</span>
								<span class="nf-kpi-card__unit">笔</span>
							</div>
						</div>
						<div class="nf-kpi-card">
							<div class="nf-kpi-card__label">本月提现金额</div>
							<div class="nf-kpi-card__value">
								<span>{{ tablemoney.income ? tablemoney.income : '0' }}</span>
								<span class="nf-kpi-card__unit">元</span>
							</div>
						</div>
						<div class="nf-kpi-card nf-kpi-card--money">
							<div class="nf-kpi-card__label">余额</div>
							<div class="nf-kpi-card__value nf-kpi-card__value--money">
								<span>{{ tablemoney.money ? tablemoney.money : '0' }}</span>
								<el-button size="mini" class="nf-inline-action" :disabled="!isAuth('userList:updatejf')"
									@click="rechargenone(tableData.userId,2)">修改</el-button>
							</div>
						</div>
						<div class="nf-kpi-card nf-kpi-card--money">
							<div class="nf-kpi-card__label">金币</div>
							<div class="nf-kpi-card__value nf-kpi-card__value--money">
								<span>{{ tablemoney.userCoin ? tablemoney.userCoin : '0' }}</span>
								<el-button size="mini" class="nf-inline-action" :disabled="!isAuth('userList:updatejf')"
									@click="rechargenoneJb(tableData.userId)">修改</el-button>
							</div>
						</div>
						<div class="nf-kpi-card">
							<div class="nf-kpi-card__label">点赞数量</div>
							<div class="nf-kpi-card__value">
								<span>{{ tablenumNum.goodCount ? tablenumNum.goodCount : '0' }}</span>
							</div>
						</div>
					</div>
									<div class="nf-profile">
					<!-- 头部概览 -->
					<div class="nf-profile__head">
						<div class="nf-profile__avatar">
							<img v-if="tableData.avatar" :src="tableData.avatar" alt="头像">
							<img v-else src="~@/assets/img/avatar.png" alt="头像">
							<el-button size="mini" class="nf-inline-action" :disabled="!isAuth('userList:update')"
								@click="avatarChange(tableData.userId,tableData.avatar,1)">修改头像</el-button>
						</div>
						<div class="nf-profile__main">
							<div class="nf-profile__name-row">
								<span class="nf-profile__name">{{ tableData.userName }}</span>
								<span class="nf-profile__status" :class="{'is-disabled': tableData.status == 2}">
									<i class="nf-profile__status-dot"></i>
									<span v-if="tableData.status == 1">正常</span>
									<span v-if="tableData.status == 2">禁用</span>
								</span>
							</div>
							<div class="nf-profile__meta">
								<span><em>邀请码</em><b>{{ tableData.invitationCode }}</b></span>
								<span><em>手机号</em><b>{{ tableData.phone ? tableData.phone : '未绑定' }}</b></span>
								<span><em>渠道</em><b>{{ tableData.platform ? tableData.platform : '-' }}</b></span>
								<span><em>注册时间</em><b>{{ tableData.createTime }}</b></span>
							</div>
						</div>
						<div class="nf-profile__actions">
							<el-button size="mini" class="nf-inline-action" :disabled="!isAuth('userList:update')"
								@click="nameChange(tableData.userId,tableData.userName)">修改名称</el-button>
							<el-button size="mini" class="nf-inline-action" :disabled="!isAuth('userList:update')"
								@click="yqmChange(tableData.userId,tableData.invitationCode)">修改邀请码</el-button>
							<el-button size="mini" class="nf-inline-action" :disabled="!isAuth('userList:update')"
								@click="phoneChange(tableData.userId,tableData.phone)">修改手机号</el-button>
							<el-button size="mini" type="warning" plain @click="ageChangeMm(tableData)">修改密码</el-button>
							<el-button size="mini" class="nf-inline-action" :disabled="!isAuth('userList:updateStatus')"
								@click="stateChange(tableData.userId)">{{ tableData.status == 2 ? '启用账号' : '禁用账号' }}</el-button>
						</div>
					</div>

					<!-- 基础资料 -->
					<div class="nf-profile__section">
						<div class="nf-profile__section-head"><i class="el-icon-user"></i><span>基础资料</span></div>
						<div class="nf-desc-grid">
							<div class="nf-desc-item">
								<div class="nf-desc-item__label">性别</div>
								<div class="nf-desc-item__value">
									<span v-if="tableData.sex==0">未设置</span>
									<span v-if="tableData.sex==1">男</span>
									<span v-if="tableData.sex==2">女</span>
									<el-button size="mini" class="nf-inline-action" :disabled="!isAuth('userList:update')"
										@click="sexChange(tableData.userId,tableData.sex,1)">修改</el-button>
								</div>
							</div>
							<div class="nf-desc-item">
								<div class="nf-desc-item__label">年龄</div>
								<div class="nf-desc-item__value">
									<span v-if="tableData.age">{{ tableData.age }}</span>
									<span v-else>未设置</span>
									<el-button size="mini" class="nf-inline-action" :disabled="!isAuth('userList:update')"
										@click="ageChange(tableData.userId,tableData.age,1)">修改</el-button>
								</div>
							</div>
							<div class="nf-desc-item">
								<div class="nf-desc-item__label">openId</div>
								<div class="nf-desc-item__value">{{ tableData.openId ? tableData.openId : '未绑定' }}</div>
							</div>
							<div class="nf-desc-item">
								<div class="nf-desc-item__label">邀请人邀请码</div>
								<div class="nf-desc-item__value">
									<span>{{ tableData.inviterCode }}</span>
									<el-button size="mini" class="nf-inline-action" :disabled="!isAuth('userList:update')"
										@click="inviterCodeChange(tableData.userId,tableData.inviterCode)">修改</el-button>
								</div>
							</div>
							<div class="nf-desc-item">
								<div class="nf-desc-item__label">邮箱</div>
								<div class="nf-desc-item__value">
									<span>{{ tableData.email }}</span>
									<el-button size="mini" class="nf-inline-action" :disabled="!isAuth('userList:update')"
										@click="ageChange(tableData.email,8)">修改</el-button>
								</div>
							</div>
							<div class="nf-desc-item nf-desc-item--full">
								<div class="nf-desc-item__label">个人简介</div>
								<div class="nf-desc-item__value">
									<span v-if="tableData.content">{{ tableData.content }}</span>
									<span v-else>-</span>
									<el-button size="mini" class="nf-inline-action" :disabled="!isAuth('userList:update')"
										@click="ageChange(tableData.userId,tableData.content,4)">修改</el-button>
								</div>
							</div>
							<div class="nf-desc-item nf-desc-item--full">
								<div class="nf-desc-item__label">自动回复</div>
								<div class="nf-desc-item__value">
									<span>{{ tableData.msg ? tableData.msg : '暂无' }}</span>
									<el-button size="mini" class="nf-inline-action" :disabled="!isAuth('userList:update')"
										@click="msgChange(tableData.userId,tableData.msg)">修改</el-button>
								</div>
							</div>
						</div>
					</div>

					<!-- 实名信息 -->
					<div class="nf-profile__section">
						<div class="nf-profile__section-head"><i class="el-icon-document"></i><span>实名信息</span></div>
						<div class="nf-desc-grid">
							<div class="nf-desc-item">
								<div class="nf-desc-item__label">是否实名</div>
								<div class="nf-desc-item__value">
									<span v-if="tableData.isAuthentication==1" class="nf-tag nf-tag--success">已实名</span>
									<span v-else class="nf-tag nf-tag--info">未实名</span>
									<el-button size="mini" class="nf-inline-action"
										:disabled="!isAuth('userList:update')&&tableData.isAuthentication==1"
										@click="shimingChange(tableData.userId,tableData.isAuthentication)">修改</el-button>
								</div>
							</div>
							<div class="nf-desc-item">
								<div class="nf-desc-item__label">姓名</div>
								<div class="nf-desc-item__value">
									<span v-if="tablenum.userCertification">{{ tablenum.userCertification.name }}</span>
									<span v-else>-</span>
								</div>
							</div>
							<div class="nf-desc-item nf-desc-item--full">
								<div class="nf-desc-item__label">身份证号</div>
								<div class="nf-desc-item__value">
									<span v-if="tablenum.userCertification">{{ tablenum.userCertification.idNumber }}</span>
									<span v-else>-</span>
								</div>
							</div>
						</div>
					</div>

					<!-- 财务与佣金 -->
					<div class="nf-profile__section">
						<div class="nf-profile__section-head"><i class="el-icon-coin"></i><span>财务与佣金</span></div>
						<div class="nf-desc-grid">
							<div class="nf-desc-item">
								<div class="nf-desc-item__label">支付宝账号</div>
								<div class="nf-desc-item__value">{{ tableData.zhiFuBao ? tableData.zhiFuBao : '未绑定' }}</div>
							</div>
							<div class="nf-desc-item">
								<div class="nf-desc-item__label">支付宝姓名</div>
								<div class="nf-desc-item__value">{{ tableData.zhiFuBaoName ? tableData.zhiFuBaoName : '未绑定' }}</div>
							</div>
							<div class="nf-desc-item">
								<div class="nf-desc-item__label">一级佣金比例</div>
								<div class="nf-desc-item__value">
									<span>{{ tableData.zhiRate ? tableData.zhiRate : '0' }}</span>
									<el-button size="mini" class="nf-inline-action" :disabled="!isAuth('userList:updatebl')"
										@click="xiugai(tableData,'zhiRate')">修改</el-button>
								</div>
							</div>
							<div class="nf-desc-item">
								<div class="nf-desc-item__label">二级佣金比例</div>
								<div class="nf-desc-item__value">
									<span>{{ tableData.feiRate ? tableData.feiRate : '0' }}</span>
									<el-button size="mini" class="nf-inline-action" :disabled="!isAuth('userList:updatebl')"
										@click="xiugai(tableData,'feiRate')">修改</el-button>
								</div>
							</div>
							<div class="nf-desc-item">
								<div class="nf-desc-item__label">礼物分成比例</div>
								<div class="nf-desc-item__value">
									<span>{{ tableData.consortiaGiftRate }}</span>
									<el-button size="mini" class="nf-inline-action" :disabled="!isAuth('userList:updatebl')"
										@click="xiugai(tableData,'consortiaGiftRate')">修改</el-button>
								</div>
							</div>
							<div class="nf-desc-item nf-desc-item--full">
								<div class="nf-desc-item__label">收款二维码</div>
								<div class="nf-desc-item__value">
									<span v-if="tableData.wxImg == null || tableData.wxImg == ''" class="nf-empty">暂无收款二维码</span>
									<div v-else class="nf-thumb">
										<el-popover placement="top-start" title="" trigger="hover">
											<img class="nf-thumb__img" :src="tableData.wxImg" alt="" slot="reference">
											<img style="width: 300px; height: auto" :src="tableData.wxImg" alt="">
										</el-popover>
									</div>
								</div>
							</div>
						</div>
					</div>

					<!-- 相册 -->
					<div class="nf-profile__section">
						<div class="nf-profile__section-head"><i class="el-icon-picture-outline"></i><span>相册</span></div>
						<div class="nf-desc-grid">
							<div class="nf-desc-item nf-desc-item--full">
								<div class="nf-desc-item__label">相册图片</div>
								<div class="nf-desc-item__value">
									<div class="nf-thumb-list" v-if="tableData.photo">
										<div class="nf-thumb" v-for="(item,index) in tableData.photo.split(',')" :key="index">
											<el-popover placement="top-start" title="" trigger="hover">
												<img class="nf-thumb__img" :src="item" alt="" slot="reference">
												<img style="width: 300px; height: auto" :src="item" alt="">
											</el-popover>
										</div>
									</div>
									<span v-else class="nf-empty">-</span>
									<el-button size="mini" class="nf-inline-action" :disabled="!isAuth('userList:update')"
										@click="ageChange(tableData.userId,tableData.photo,3)">修改</el-button>
								</div>
							</div>
						</div>
					</div>
				</div>
				</div>
			</el-tab-pane>
			<el-tab-pane label="提现记录" name="sixth">
				<el-table v-loading="tableDataLoading" :data="withdrawData.list">
					<el-table-column fixed prop="id" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="zhifubao" label="支付宝账号">
						<template slot-scope="scope">
							<span style="color: #4f9dec;cursor: pointer;"
								@click="updates(scope.row)">{{scope.row.zhifubao ? scope.row.zhifubao : '未绑定'}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="zhifubaoName" label="支付宝名称">
						<template slot-scope="scope">
							<span>{{scope.row.zhifubaoName ? scope.row.zhifubaoName : '未绑定'}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="classify" label="提现方式" width="100">
						<template slot-scope="scope">
							<span v-if="scope.row.classify == 1">支付宝</span>
							<span v-if="scope.row.classify == 2">微信小程序</span>
							<span v-if="scope.row.classify == 3">微信公众号</span>
						</template>
					</el-table-column>
					<el-table-column prop="money" label="提现金额" width="100">
					</el-table-column>
					<el-table-column prop="state" label="状态" width="100" fixed="right">
						<template slot-scope="scope">
							<span style="color: #4f9dec;cursor: pointer;" v-if="scope.row.state == 0">待转账</span>
							<span v-if="scope.row.state == 1">已转账</span>
							<span v-if="scope.row.state == -1">已退款</span>
						</template>
					</el-table-column>
					<el-table-column prop="refund" label="退款原因" width="220">
					</el-table-column>
					<el-table-column prop="createAt" label="申请时间" width="170">
					</el-table-column>
					<el-table-column prop="outAt" label="转账/退款时间" width="180">
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeTx" @current-change="handleCurrentChangeTx"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next,jumper" :total="withdrawData.totalCount">
					</el-pagination>
				</div>
			</el-tab-pane>
			<el-tab-pane label="钱包明细" name="eighth">
				<el-table v-loading="tableDataLoading" :data="walletData.records">
					<el-table-column prop="id" label="编号" width="100"></el-table-column>
					<!-- <el-table-column prop="classify" label="支付类型" width="100">
						<template slot-scope="scope">
							<span v-if="scope.row.classify == 1">开通会员</span>
							<span v-if="scope.row.classify == 2">购买发布次数</span>
							<span v-if="scope.row.classify == 3">店铺入驻费</span>
							<span v-if="scope.row.classify == 4">佣金分成</span>
							<span v-if="scope.row.classify == 5">金币充值</span>
							<span v-if="scope.row.classify == 6">金币支出</span>
							<span v-if="scope.row.classify == 7">钱包购买金币</span>
							<span v-if="scope.row.classify == 8">后台修改</span>
							<span v-if="scope.row.classify == 9">赠送礼物</span>
							<span v-if="scope.row.classify == 10">接受礼物</span>
						</template>
					</el-table-column> -->
					<el-table-column prop="title" label="标题"></el-table-column>
					<el-table-column prop="content" label="内容"></el-table-column>
					<el-table-column prop="money" label="金额" width="100">
						<template slot-scope="scope">
							<span style="color: #f56c6c;" v-if="scope.row.flag==2">- {{ scope.row.money }}</span>
							<span style="color: #006600;" v-if="scope.row.flag==1">+ {{ scope.row.money }}</span>
						</template>
					</el-table-column>
					<el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeQb" @current-change="handleCurrentChangeQb"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next,jumper" :total="walletData.total">
					</el-pagination>
				</div>
			</el-tab-pane>
			<el-tab-pane label="金币明细" name="jinbi">
				<el-table v-loading="tableDataLoading" :data="walletDataJb.list">
					<el-table-column prop="id" label="编号" width="100"></el-table-column>
					<el-table-column prop="title" label="标题"></el-table-column>
					<el-table-column prop="content" label="内容"></el-table-column>
					<el-table-column prop="money" label="金额" width="100">
						<template slot-scope="scope">
							<span style="color: #f56c6c;" v-if="scope.row.classify==6">- {{ scope.row.money }}</span>
							<span style="color: #006600;" v-if="scope.row.classify==5">+ {{ scope.row.money }}</span>
						</template>
					</el-table-column>
					<el-table-column prop="create_time" label="创建时间" width="180"></el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeJb" @current-change="handleCurrentChangeJb"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next,jumper" :total="walletDataJb.total">
					</el-pagination>
				</div>
			</el-tab-pane>
			<el-tab-pane label="支付明细" name="seventh">
				<div style="display: inline-block;">
					<span>开始时间：</span>
					<el-date-picker style="width: 160px;margin-left: 10px;" v-model="startTime" align="right"
						type="date" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间">
					</el-date-picker>&nbsp;&nbsp;&nbsp;
					<span>截止时间：</span>
					<el-date-picker style="width: 160px;margin-left: 10px;" v-model="endTime" align="right" type="date"
						format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择截止时间">
					</el-date-picker>
					<el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="timeDate2">
						查询</el-button>
				</div>
				<el-table v-loading="tableDataLoading" :data="rechargeData.list">
					<el-table-column prop="id" label="编号" width="50"></el-table-column>
					<el-table-column prop="orderId" label="支付订单号" width="200"></el-table-column>
					<el-table-column prop="money" label="支付金额"></el-table-column>
					<el-table-column label="支付类型" width="120">
						<template slot-scope="scope">
							<span v-if="scope.row.type == 2">购买复活卡</span>
							<span v-else>报名活动</span>
						</template>
					</el-table-column>
					<el-table-column label="支付方式">
						<template slot-scope="scope">
							<span style="color: #4f9dec;cursor: pointer;" v-if="scope.row.classify == 1">app微信</span>
							<span style="color: #4f9dec;cursor: pointer;"
								v-else-if="scope.row.classify == 2">微信公众号</span>
							<span style="color: #4f9dec;cursor: pointer;"
								v-else-if="scope.row.classify == 3">微信小程序</span>
							<span style="color: #4f9dec;cursor: pointer;"
								v-else-if="scope.row.classify == 4">app支付宝</span>
							<span style="color: #4f9dec;cursor: pointer;"
								v-else-if="scope.row.classify == 5">h5支付宝</span>
							<span style="color: #4f9dec;cursor: pointer;" v-else-if="scope.row.classify == 6">零钱</span>
							<span style="color: #4f9dec;cursor: pointer;" v-else>暂无</span>
						</template>
					</el-table-column>
					<el-table-column label="状态">
						<template slot-scope="scope">
							<span style="color: #4f9dec;cursor: pointer;" v-if="scope.row.state == 0">待支付</span>
							<span style="color: #4f9dec;cursor: pointer;" v-if="scope.row.state == 1">支付成功</span>
							<span style="color: #4f9dec;cursor: pointer;" v-if="scope.row.state == 2">支付失败</span>
						</template>
					</el-table-column>
					<el-table-column prop="createTime" label="创建时间" width="170">
					</el-table-column>
					<el-table-column prop="payTime" label="支付时间" width="170">
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeZf" @current-change="handleCurrentChangeZf"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next,jumper" :total="rechargeData.totalCount">
					</el-pagination>
				</div>
			</el-tab-pane>


			<!-- <el-tab-pane label="我的粉丝" name="fensi">
				<el-table v-loading="tableDataLoading" :data="fensiData.list">
					<el-table-column prop="userId" label="编号" width="80"></el-table-column>
					<el-table-column prop="userName" label="用户名">
						<template slot-scope="scope">
							<span style="color: #f56c6c;cursor:pointer"
								@click="updates(scope.row)">{{ scope.row.userName }}</span>
						</template>
					</el-table-column>
					<el-table-column prop="avatar" label="用户头像">
						<template slot-scope="scope">
							<img v-if="scope.row.avatar==null" src="~@/assets/img/avatar.png" alt="" width="40"
								height="40">
							<img v-else :src="scope.row.avatar" alt="" width="40" height="40">
						</template>
					</el-table-column>
					<el-table-column prop="status" label="是否相互关注" align="center">
						<template slot-scope="scope">
							<div v-if='scope.row.status==1' style="color: #0074D9;">是
							</div>
							<div v-if='scope.row.status==2' style="color: #0074D9;cursor:pointer">否</div>
						</template>
					</el-table-column>
					<el-table-column prop="updateTime" label="创建时间" width="160">
					</el-table-column>
					<el-table-column fixed="right" prop="status" label="操作" width="100">
						<template slot-scope="scope">
							<el-button size="mini" type="danger" v-if='scope.row.status==1'
								:disabled="!isAuth('userList:delete')" @click="select(scope.row)">取消关注</el-button>
							<el-button size="mini" type="danger" v-if='scope.row.status==2'
								:disabled="!isAuth('userList:delete')" @click="select(scope.row)">关注TA</el-button>
						</template>
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeFs" @current-change="handleCurrentChangeFs"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next,jumper" :total="fensiData.totalCount">
					</el-pagination>
				</div>
			</el-tab-pane> -->
			<!-- <el-tab-pane label="我的关注" name="guanzhu">
				<el-table v-loading="tableDataLoading" :data="guanzhuData.list">
					<el-table-column prop="userId" label="编号" width="80"></el-table-column>
					<el-table-column prop="userName" label="用户名">
						<template slot-scope="scope">
							<span style="color: #f56c6c;cursor:pointer"
								@click="updates(scope.row)">{{ scope.row.userName }}</span>
						</template>
					</el-table-column>
					<el-table-column prop="avatar" label="用户头像">
						<template slot-scope="scope">
							<img v-if="scope.row.avatar==null" src="~@/assets/img/avatar.png" alt="" width="40"
								height="40">
							<img v-else :src="scope.row.avatar" alt="" width="40" height="40">
						</template>
					</el-table-column>
					<el-table-column prop="status" label="是否相互关注" align="center">
						<template slot-scope="scope">
							<div v-if='scope.row.status==1' style="color: #0074D9;">是</div>
							<div v-if='scope.row.status==2' style="color: #0074D9;cursor:pointer">否</div>
						</template>
					</el-table-column>
					<el-table-column prop="updateTime" label="创建时间" width="160">
					</el-table-column>
					<el-table-column fixed="right" prop="status" label="操作" width="100">
						<template slot-scope="scope">
							<el-button size="mini" type="danger" :disabled="!isAuth('userList:delete')"
								@click="select(scope.row)">取消关注</el-button>
						</template>
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeGz" @current-change="handleCurrentChangeGz"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next,jumper" :total="guanzhuData.totalCount">
					</el-pagination>
				</div>
			</el-tab-pane> -->
			<el-tab-pane label="聊天记录" name="ltjl">
				<el-table v-loading="tableDataLoading" :data="liaotianData.list">
					<el-table-column fixed prop="chatConversationId" label="id" width="80">
					</el-table-column>
					<el-table-column prop="nickName" label="用户昵称" width="150">
						<template slot-scope="scope">
							<div style="color: #4f9dec;cursor: pointer;">
								{{scope.row.userName ? scope.row.userName : '未绑定'}}
							</div>
							<div style="color: #4f9dec;cursor: pointer;" @click="updates1(scope.row.byUserId)">
								{{scope.row.byUserName ? scope.row.byUserName : '未绑定'}}
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="picture" label="用户头像">
						<template slot-scope="scope">
							<div v-if="scope.row.avatar == null || scope.row.avatar == ''">
								暂无图片
							</div>
							<div v-else>
								<el-popover placement="top-start" title="" trigger="hover">
									<img style="width: 50px; height: 50px" :src="scope.row.avatar" alt=""
										slot="reference">
									<img style="width: 200px; height: 200px" :src="scope.row.avatar" alt="">
								</el-popover>
							</div>
							<div v-if="scope.row.byAvatar == null || scope.row.byAvatar == ''">
								暂无图片
							</div>
							<div v-else style="margin-top: 5px;">
								<el-popover placement="top-start" title="" trigger="hover">
									<img style="width: 50px; height: 50px" :src="scope.row.byAvatar" alt=""
										slot="reference">
									<img style="width: 200px; height: 200px" :src="scope.row.byAvatar" alt="">
								</el-popover>
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="content" label="最新聊天内容">
						<template slot-scope="scope">
							<div v-if="scope.row.messageType==1" class="html1" v-html="scope.row.content"></div>
							<div v-if="scope.row.messageType==2">
								<el-popover placement="top-start" title="" trigger="hover">
									<img style="width: 50px; height: 50px" :src="scope.row.content" alt=""
										slot="reference">
									<img style="width: 200px; height: 200px" :src="scope.row.content" alt="">
								</el-popover>
							</div>
							<div v-if="scope.row.messageType==3">
								<audio :src="scope.row.content" type="audio/wav" controls="controls"></audio>
							</div>
							<div v-if="scope.row.messageType==4">
								<el-popover placement="top-start" title="" trigger="hover">
									<img style="width: 50px; height: 50px"
										:src="$http.adornUrl('emoji/'+scope.row.content)" alt=""
										slot="reference">
									<img style="width: 200px; height: 200px"
										:src="$http.adornUrl('emoji/'+scope.row.content)" alt="">
								</el-popover>
							</div>
							<div v-if="scope.row.messageType==6">
								<img style="width: 20px;margin-right: 10px;" src="../../assets/img/tonghua.png" alt=""
									slot="reference">语音通话
								<!-- <el-popover placement="top-start" title="" trigger="hover">
									
									<img style="width: 200px; height: 200px"
										:src="$http.adornUrl('emoji/'+scope.row.content)" alt="">
								</el-popover> -->
							</div>
							<div v-if="scope.row.messageType==5">
								<img style="width: 20px;margin-right: 10px;" src="../../assets/img/shipun.png" alt=""
									slot="reference">视频通话
								<!-- <el-popover placement="top-start" title="" trigger="hover">
									<img style="width: 50px; height: 50px"
										:src="$http.adornUrl('emoji/'+scope.row.content)" alt="" slot="reference">
									<img style="width: 200px; height: 200px"
										:src="$http.adornUrl('emoji/'+scope.row.content)" alt="">
								</el-popover> -->
							</div>
							<div v-if="scope.row.messageType==7">
								<div>
									赠送礼物
								</div>
							</div>
							<div v-if="scope.row.messageType==8">
								<div>自己微信号：{{scope.row.content}}</div>
								<div v-if="scope.row.wxStatus==2">对方微信号：{{scope.row.byContent}}</div>
							</div>
							<div v-if="scope.row.messageType==9">
								消息通知
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="updateTime" label="创建时间" width="160">
					</el-table-column>
					<el-table-column fixed='right' prop="contentCount" label="状态" width="100">
						<template slot-scope="scope">
							<span style="color: #4f9dec;" v-if="scope.row.contentCount==0 ">未读</span>
							<span v-if="scope.row.contentCount == 1 ">已读</span>
						</template>
					</el-table-column>
					<el-table-column fixed='right' label="操作" width="150">
						<template slot-scope="scope">
							<el-button size="mini" type="primary" @click="complainDetails(scope.row)">聊天内容
							</el-button>
						</template>
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeLtjl" @current-change="handleCurrentChangeLtjl"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next,jumper" :total="liaotianData.totalCount">
					</el-pagination>
				</div>
			</el-tab-pane>
			<!-- 我的常用语 -->
			<!-- <el-tab-pane label="我的常用语" name="guanjianci">
				<el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="add">添加
				</el-button>
				<el-table v-loading="tableDataLoading" :data="guanjianciData.list">
					<el-table-column prop="id" label="编号" width="80"></el-table-column>
					<el-table-column prop="content" label="内容"></el-table-column>
					<el-table-column prop="createAt" label="创建时间" width="160"></el-table-column>
					<el-table-column prop="createAt" label="操作" width="180">
						<template slot-scope="scope">
							<el-button style="margin-left:15px;" size="mini" type="primary" icon="document"
								@click="updateGjc(scope.row)">编辑
							</el-button>
							<el-button style="margin-left:15px;" size="mini" type="danger" icon="document"
								@click="deletes(scope.row)">删除
							</el-button>
						</template>
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChange13" @current-change="handleCurrentChange13"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next,jumper" :total="guanjianciData.totalCount">
					</el-pagination>
				</div>
			</el-tab-pane> -->
			<!-- 我的团队 -->
			<el-tab-pane label="我的团队" name="tuandui">
				<div>
					<span>等级：</span>
					<el-select v-model="types" style="width:150px;margin-left: 10px;" @change="animeDat(types)">
						<el-option v-for="item in typesList" :key="item.type" :label="item.name" :value="item.type">
						</el-option>
					</el-select>&nbsp;&nbsp;&nbsp;
				</div>
				<el-table v-loading="tableDataLoading" :data="tuanduiData.list">
					<el-table-column fixed prop="userId" label="id" width="80">
					</el-table-column>
					<el-table-column prop="nickName" label="用户昵称" width="150">
						<template slot-scope="scope">
							<div style="color: #4f9dec;cursor: pointer;" @click="updates(scope.row)">
								{{scope.row.userName ? scope.row.userName : '未绑定'}}
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="avatar" label="用户头像">
						<template slot-scope="scope">
							<div style="margin-top: 5px;" v-if="scope.row.avatar">
								<el-popover placement="top-start" title="" trigger="hover">
									<img style="width: 50px; height: 50px" :src="scope.row.avatar" alt=""
										slot="reference">
									<img style="width: 200px; height: 200px" :src="scope.row.avatar" alt="">
								</el-popover>
							</div>
							<div v-else><img style="width: 50px; height: 50px" src="~@/assets/img/avatar.png" alt=""
									slot="reference">
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="money" label="收益">
					</el-table-column>
					<el-table-column prop="createTime" label="创建时间" width="160">
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeTd" @current-change="handleCurrentChangeTd"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next,jumper" :total="tuanduiData.totalCount">
					</el-pagination>
				</div>
			</el-tab-pane>

			<!-- 我的动态 -->
			<el-tab-pane label="我的动态" name="dongtai">
				<el-table v-loading="tableDataLoading" :data="dongtaiData.records">
					<el-table-column fixed prop="talkId" label="编号" width="80"></el-table-column>
					<el-table-column prop="content" label="发布内容">
					</el-table-column>
					<el-table-column prop="imgUrl" label="发布图片" width="210">
						<template slot-scope="scope">
							<div v-if="scope.row.img">
								<div v-for="(item,index) in scope.row.img.split(',')"
									style="display: inline-block;width: 60px;">
									<el-popover placement="top-start" title="" trigger="hover">
										<img style="width: 50px; height: 50px;margin-bottom: 10px;" :src="item" alt=""
											slot="reference">
										<img style="width: 300px; height: auto" :src="item" alt="">
									</el-popover>
								</div>
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="videoUrl" label="发布视频" width="210">
						<template slot-scope="scope">
							<div>
								<video style="width: 100px;height: 100px;" v-if="scope.row.videoUrl"
									:src="scope.row.videoUrl" type="audio/wav" controls="controls"></video>
								<span v-else>暂无视频</span>
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="commentCount" label="评论次数" width="80"></el-table-column>
					<el-table-column prop="goodCount" label="点赞次数" width="80"></el-table-column>
					<el-table-column prop="goodNum" label="虚拟点赞次数" width="80">
						<template slot-scope="scope">
							<div>{{scope.row.goodNum?scope.row.goodNum:0}}</div>
						</template>
					</el-table-column>
					<el-table-column prop="shareNum" label="转发次数" width="80"></el-table-column>

					<el-table-column prop="province" label="省份" width="100">
					</el-table-column>
					<el-table-column prop="city" label="城市" width="100">
					</el-table-column>
					<el-table-column prop="district" label="区县" width="100">
					</el-table-column>
					<el-table-column prop="address" label="详细地址" width="160">
					</el-table-column>
					<el-table-column prop="address" label="地址经纬度" width="160">
						<template slot-scope="scope">
							<div>经度：{{scope.row.longitude}}</div>
							<div>纬度：{{scope.row.latitude}}</div>
						</template>
					</el-table-column>
					<el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
					<el-table-column label="操作" width="150" align="center" fixed="right">
						<template slot-scope="scope">
							<el-button size="mini" type="primary" @click="talkAbout(scope.row)" style="margin: 5px;">
								评论列表</el-button>
							<el-button size="mini" type="danger" :disabled="!isAuth('dynamic:delete')"
								style="margin: 5px;" @click="advertdeletes(scope.row)">删除评论</el-button>
						</template>
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeDt" @current-change="handleCurrentChangeDt"
						:page-sizes="[10, 20, 30, 40]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next" :total="dongtaiData.total">
					</el-pagination>
				</div>
			</el-tab-pane>
			<!-- 我的点赞 -->
			<el-tab-pane label="我的点赞" name="dianzan">
				<el-table v-loading="tableDataLoading" :data="dianzanData.records">
					<el-table-column fixed prop="talkId" label="编号" width="80"></el-table-column>
					<el-table-column prop="nickName" label="发布用户" width="150">
						<template slot-scope="scope">
							<span style="color: #4f9dec;cursor: pointer;"
								@click="updates(scope.row)">{{ scope.row.nickName?scope.row.nickName:'未绑定' }}</span>
						</template>
					</el-table-column>
					<el-table-column prop="imageUrl" label="用户头像" width="100">
						<template slot-scope="scope">
							<img :src="scope.row.imageUrl" alt="" width="60px" height="60">
						</template>
					</el-table-column>
					<el-table-column prop="content" label="发布内容" width="300">
						<template slot-scope="scope">
							<el-popover placement="top-start" title="" trigger="hover">
								<div style="display: -webkit-box;-webkit-box-orient: vertical;-webkit-line-clamp: 3;overflow: hidden;max-height:80px;"
									slot="reference">{{scope.row.content}}</div>
								<div style="width: 300px;">{{scope.row.content}}</div>
							</el-popover>
						</template>
					</el-table-column>
					<el-table-column prop="imgUrl" label="发布图片" width="210">
						<template slot-scope="scope">
							<div v-if="scope.row.img">
								<div v-for="(item,index) in scope.row.img.split(',')"
									style="display: inline-block;width: 60px;">
									<el-popover placement="top-start" title="" trigger="hover">
										<img style="width: 50px; height: 50px;margin-bottom: 10px;" :src="item" alt=""
											slot="reference">
										<img style="width: 300px; height: auto" :src="item" alt="">
									</el-popover>
								</div>
							</div>
							<div v-else>暂无图片</div>
						</template>
					</el-table-column>
					<el-table-column prop="videoUrl" label="发布视频" width="210">
						<template slot-scope="scope">
							<div>
								<video style="width: 100px;height: 100px;" v-if="scope.row.videoUrl"
									:src="scope.row.videoUrl" type="audio/wav" controls="controls"></video>

								<span v-else>暂无视频</span>
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="commentCount" label="评论次数" width="80">
					</el-table-column>
					<el-table-column prop="goodCount" label="点赞次数" width="80"></el-table-column>
					<el-table-column prop="goodNum" label="虚拟点赞次数" width="80">
						<template slot-scope="scope">
							<div>{{scope.row.goodNum?scope.row.goodNum:0}}</div>
						</template>
					</el-table-column>
					<el-table-column prop="adminBrowseCount" label="浏览数" width="80">
						<template slot-scope="scope">
							<div>{{scope.row.adminBrowseCount?scope.row.adminBrowseCount:0}}</div>
						</template>
					</el-table-column>
					<el-table-column prop="province" label="省份" width="100">
					</el-table-column>
					<el-table-column prop="city" label="城市" width="100">
					</el-table-column>
					<el-table-column prop="district" label="区县" width="100">
					</el-table-column>
					<el-table-column prop="address" label="详细地址" width="160">
					</el-table-column>
					<el-table-column prop="longitude" label="地址经纬度" width="160">
						<template slot-scope="scope">
							<div>经度：{{scope.row.longitude}}</div>
							<div>纬度：{{scope.row.latitude}}</div>
						</template>
					</el-table-column>
					<!-- <el-table-column prop="shareNum" label="转发次数" width="80"></el-table-column> -->
					<el-table-column prop="status" label="状态" width="80" fixed="right">
						<template slot-scope="scope">
							<span v-if="scope.row.status=='1'">待审核</span>
							<span v-if="scope.row.status=='2'">已发布</span>
							<span v-if="scope.row.status=='3'">已下架</span>
						</template>
					</el-table-column>
					<el-table-column prop="auditContent" label="审核/下架理由" width="180"></el-table-column>
					<el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChange16" @current-change="handleCurrentChange16"
						:page-sizes="[10, 20, 30, 40]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next" :total="dianzanData.total">
					</el-pagination>
				</div>
			</el-tab-pane>
			<!-- 主页浏览记录列表 -->
			<el-tab-pane label="主页浏览记录列表" name="zhuyeliulan">
				<el-table v-loading="tableDataLoading" :data="zyllData.list">
					<el-table-column prop="userId" label="id" width="80">
					</el-table-column>
					<el-table-column prop="nickName" label="用户昵称">
						<template slot-scope="scope">
							<div style="color: #4f9dec;cursor: pointer;" @click="updates(scope.row.byUserEntity)">
								{{scope.row.byUserEntity ? scope.row.byUserEntity.userName : '未绑定'}}
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="avatar" label="用户头像">
						<template slot-scope="scope">
							<div style="margin-top: 5px;" v-if="scope.row.byUserEntity">
								<el-popover placement="top-start" title="" trigger="hover">
									<img style="width: 50px; height: 50px" v-if="scope.row.byUserEntity.avatar" :src="scope.row.byUserEntity.avatar" alt=""
										slot="reference">
									<img v-else style="width: 50px; height: 50px" src="~@/assets/img/avatar.png" alt=""
											slot="reference">
									<img  v-if="scope.row.byUserEntity.avatar" style="width: 200px; height: 200px" :src="scope.row.byUserEntity.avatar" alt="">
									<img  v-else style="width: 200px; height: 200px" src="~@/assets/img/avatar.png" alt="">
								</el-popover>
							</div>
							<div v-else><img style="width: 50px; height: 50px" src="~@/assets/img/avatar.png" alt=""
									slot="reference">
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="createAt" label="创建时间" width="160"></el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeLl" @current-change="handleCurrentChangeLl"
						:page-sizes="[10, 20, 30, 40]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next" :total="zyllData.totalCount">
					</el-pagination>
				</div>
			</el-tab-pane>
			<!-- 我的评论 -->
			<!-- <el-tab-pane label="我的评论" name="pinglun">
			  <el-table v-loading="tableDataLoading" :data="pinglunData.list">
			    <el-table-column fixed prop="id" label="编号" width="80">
			    </el-table-column>
			    <el-table-column prop="content" label="积分明细">
			    </el-table-column>
			    <el-table-column label="积分" width="80">
			      <template slot-scope="scope">
			        <span style="color: #f56c6c;">{{scope.row.num}}</span>
			      </template>
			    </el-table-column>
			    <el-table-column prop="createTime" label="创建时间" width="180">
			    </el-table-column>
			  </el-table>
			  <div style="text-align: center;margin-top: 10px;">
			    <el-pagination @size-change="handleSizeChange17" @current-change="handleCurrentChange17"
			      :page-sizes="[10, 20, 30, 40]" :page-size="limit" :current-page="page" layout="total,sizes, prev, pager, next"
			      :total="pinglunData.totalCount">
			    </el-pagination>
			  </div>
			</el-tab-pane> -->

			<!-- 我的投诉 -->
			<el-tab-pane label="我的投诉" name="tousu">
				<el-table v-loading="tableDataLoading" :data="tousuData.list">
					<el-table-column prop="id" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="userName" label="被投诉用户">
						<template slot-scope="scope">
							<div style="color: #0066CC;cursor: pointer;" @click="updates1(scope.row.byUserId)">
								{{scope.row.byUserName}}
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="platform" label="投诉类型">
						<template slot-scope="scope">
							<div v-if="scope.row.platform==1">聊天投诉</div>
							<div v-if="scope.row.platform==2">用户投诉</div>
							<div v-if="scope.row.platform==3">动态投诉</div>
							<div v-if="scope.row.platform==4">活动投诉</div>
							<div v-if="scope.row.platform==5">评论投诉</div>
							<div v-if="scope.row.platform==6">店铺投诉</div>
						</template>
					</el-table-column>
					<el-table-column prop="content" label="投诉内容" width="200">
					</el-table-column>
					<el-table-column prop="image" label="图片" width="150">
						<template slot-scope="scope">
							<div v-for="(item,index) in scope.row.image" :key="index"
								style="display: inline-block; margin: 3px;">
								<el-popover placement="top-start" title="" trigger="hover">
									<img style="width: 50px; height: 50px" :src="item" alt="" slot="reference">
									<img style="width: 300px; height: auto" :src="item" alt="">
								</el-popover>
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="status" label="状态">
						<template slot-scope="scope">
							<div v-if="scope.row.status==0">待审核</div>
							<div v-else>已审核</div>
						</template>
					</el-table-column>
					<el-table-column prop="status" label="处理结果">
						<template slot-scope="scope">
							<div v-if="scope.row.status==0">待处理</div>
							<div v-if="scope.row.status==1">不处理</div>
							<div v-if="scope.row.status==2">已封号</div>
							<div v-if="scope.row.status==3">已删除</div>
						</template>
					</el-table-column>
					<el-table-column prop="auditContent" label="审核内容">
					</el-table-column>
					<el-table-column prop="createAt" label="创建时间">
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeXxts" @current-change="handleCurrentChangeXxts"
						:page-sizes="[10, 20, 30, 40]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next" :total="tousuData.totalCount">
					</el-pagination>
				</div>
			</el-tab-pane>
			<el-tab-pane label="我的消息" name="xiaoxi">
				<el-table v-loading="tableDataLoading" :data="tousuData.list">
					<el-table-column prop="id" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="title" label="消息标题">
					</el-table-column>
					<el-table-column prop="content" label="消息内容">
					</el-table-column>
					<el-table-column prop="createAt" label="创建时间">
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeXxts" @current-change="handleCurrentChangeXxts"
						:page-sizes="[10, 20, 30, 40]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next" :total="tousuData.totalCount">
					</el-pagination>
				</div>
			</el-tab-pane>

			<!-- 我的动态评论 -->
			<el-tab-pane label="我的动态评论" name="dongtaipinglun">
				<el-table v-loading="tableDataLoading" :data="pinglunjiluData.records">
					<el-table-column prop="commentId" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="content" label="评论内容">
					</el-table-column>
					<el-table-column prop="phone" label="手机号">
					</el-table-column>
					<!-- <el-table-column prop="province" label="省份" width="100">
					</el-table-column> -->
					<el-table-column prop="goodCount" label="点赞次数" width="80"></el-table-column>
					<el-table-column prop="goodNum" label="虚拟点赞次数" width="100">
						<template slot-scope="scope">
							<div>{{scope.row.goodNum?scope.row.goodNum:0}}</div>
						</template>
					</el-table-column>
					<el-table-column prop="createTime" label="创建时间" width="180">
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangedtpl" @current-change="handleCurrentChangedtpl"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next,jumper" :total="pinglunjiluData.total">
					</el-pagination>
				</div>
			</el-tab-pane>

			<!-- 资料列表 -->
			<el-tab-pane label="资料列表" name="heimingdan">
				<el-table v-loading="tableDataLoading" :data="heimingdanData.list">
					<el-table-column prop="userId" label="编号" width="80"></el-table-column>
					<el-table-column label="是否置顶" prop="isTop" fixed="left">
						<template slot-scope="scope">
							<span v-if="scope.row.isTop==1" style="color: #13ce66;">是</span>
							<span v-else style="color: #ff4949;">否</span>
						</template>
					</el-table-column>
					<el-table-column label="昵称" prop="userName">
						<template slot-scope="scope">
							<span style="color: #4f9dec;cursor: pointer;" @click="updates(scope.row)">{{
									scope.row.userName ? scope.row.userName : '未绑定'
								}}</span>
						</template>
					</el-table-column>
					<el-table-column label="性别" prop="sex">
						<template slot-scope="scope">
							<span v-if="scope.row.sex==1">男</span>
							<span v-if="scope.row.sex==2">女</span>
						</template>
					</el-table-column>
					<el-table-column label="个人形象" prop="userImages" width="230">
						<template slot-scope="scope">
							<div v-if="scope.row.userImages == null || scope.row.userImages == ''">
								暂无图片
							</div>
							<div v-if="scope.row.userImages">
								<el-popover v-for="(item,index) in scope.row.userImages.split(',')" :key="index"
									placement="top-start" style="margin-right: 5px" title="" trigger="hover">
									<img slot="reference" :src="item" alt=""
										style="width: 50px; height: 50px;margin: 3px;">
									<img :src="item" alt="" style="width: 200px; height: 200px">
								</el-popover>
							</div>
						</template>
					</el-table-column>
					<el-table-column label="生日" prop="birthday">
					</el-table-column>
					<el-table-column label="身高" prop="height">
					</el-table-column>
					<el-table-column label="体重" prop="weight">
					</el-table-column>
					<el-table-column label="学历" prop="qualification">
					</el-table-column>
					<el-table-column label="职业" prop="occupation">
					</el-table-column>
					<el-table-column label="公司" prop="corporation">
					</el-table-column>
					<el-table-column label="月收入" prop="monthlyIncome">
					</el-table-column>
					<el-table-column label="家乡" prop="addressProvince">
						<template slot-scope="scope">
							<span >{{scope.row.homeTownProvince}}{{scope.row.homeTownCity}}{{scope.row.homeTownDistricts}}</span>
						</template>
					</el-table-column>
					<el-table-column label="所在地" prop="addressProvince">
						<template slot-scope="scope">
							<span >{{scope.row.addressProvince}}{{scope.row.addressCity}}{{scope.row.addressDistricts}}</span>
						</template>
					</el-table-column>
					
					<el-table-column label="婚姻状态" prop="maritalStatus">
						<template slot-scope="scope">
							<span v-if="scope.row.maritalStatus==1">未婚</span>
							<span v-if="scope.row.maritalStatus==2">离异</span>
							<span v-if="scope.row.maritalStatus==3">已婚</span>
							<span v-if="scope.row.maritalStatus==4">丧偶</span>
						</template>
					</el-table-column>
					<el-table-column label="有无房产" prop="isHouse">
						<template slot-scope="scope">
							<span v-if="scope.row.isHouse==1">有</span>
							<span v-else>无</span>
						</template>
					</el-table-column>
					<el-table-column label="购车情况" prop="isCar">
						<template slot-scope="scope">
							<span v-if="scope.row.isCar==1">有</span>
							<span v-else>无</span>
						</template>
					</el-table-column>
					<el-table-column label="是否开启语音聊天" prop="isVoiceChat">
						<template slot-scope="scope">
							<span v-if="scope.row.isVoiceChat==1">是</span>
							<span v-else>否</span>
						</template>
					</el-table-column>
					<el-table-column label="是否开启视频聊天" prop="isVideoChat">
						<template slot-scope="scope">
							<span v-if="scope.row.isVideoChat==1">是</span>
							<span v-else>否</span>
						</template>
					</el-table-column>
					<el-table-column label="语音聊天收费" prop="voiceChatPrice">
					</el-table-column>
					<el-table-column label="视频聊天收费" prop="videoChatPrice">
					</el-table-column>
					<el-table-column label="是否高颜值" prop="isBeautiful">
						<template slot-scope="scope">
							<span v-if="scope.row.isBeautiful==1">是</span>
							<span v-else>否</span>
						</template>
					</el-table-column>
					<el-table-column label="是否特惠" prop="isPreference">
						<template slot-scope="scope">
							<span v-if="scope.row.isPreference==1">是</span>
							<span v-else>否</span>
						</template>
					</el-table-column>
					<el-table-column label="兴趣爱好" prop="hobbiesInterests" width="200">
						<template slot-scope="scope">
						  <el-popover placement="top-start" title="" trigger="hover">
						    <div
						      style="display: -webkit-box;-webkit-box-orient: vertical;-webkit-line-clamp: 3;overflow: hidden;max-height:80px;"
						      slot="reference">{{scope.row.hobbiesInterests}}</div>
						    <div style="width: 300px;">{{scope.row.hobbiesInterests}}</div>
						  </el-popover>
						</template>
					</el-table-column>
					<el-table-column label="自我介绍" prop="introduceYourself" width="200">
						<template slot-scope="scope">
						  <el-popover placement="top-start" title="" trigger="hover">
						    <div
						      style="display: -webkit-box;-webkit-box-orient: vertical;-webkit-line-clamp: 3;overflow: hidden;max-height:80px;"
						      slot="reference">{{scope.row.introduceYourself}}</div>
						    <div style="width: 300px;">{{scope.row.introduceYourself}}</div>
						  </el-popover>
						</template>
					</el-table-column>
					<el-table-column label="创建时间" prop="createTime">
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeHmd" @current-change="handleCurrentChangeHmd"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next,jumper" :total="heimingdanData.totalCount">
					</el-pagination>
				</div>
			</el-tab-pane>

			<!-- <el-tab-pane label="我的申请" name="shenqing">
				<el-table v-loading="tableDataLoading" :data="shenqingdanData.records">
					<el-table-column fixed prop="userApplyId" label="编号" width="50">
					</el-table-column>
					<el-table-column label="申请人昵称" prop="userName" width="180" >
						<template slot-scope="scope">
							<span style="color: #4f9dec;cursor: pointer;" @click="updates(scope.row)">{{
									scope.row.userName ? scope.row.userName : '未绑定'
								}}</span>
						</template>
					</el-table-column>
					<el-table-column label="申请人手机号码" prop="phone" width="120">
					</el-table-column>
					<el-table-column label="发布人昵称" prop="userName" width="120">
						<template slot-scope="scope">
							<span style="color: #4f9dec;cursor: pointer;"  @click="updates(scope.row)">{{
									scope.row.issueUserName ? scope.row.issueUserName : '未绑定'
								}}</span>
						</template>
					</el-table-column>
					<el-table-column label="发布人手机号码" prop="issuePhone" width="120">
					</el-table-column>
									
					<el-table-column label="拒绝理由" prop="auditContent" width="300">
					</el-table-column>
					<el-table-column prop="createTime" label="创建时间">
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeSq" @current-change="handleCurrentChangeSq"
						:page-sizes="[10, 20, 30, 40]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next" :total="liwuData.total">
					</el-pagination>
				</div>
			</el-tab-pane> -->

			<el-tab-pane label="我的礼物" name="liwu">
				<el-table v-loading="tableDataLoading" :data="liwuData.list">
					<el-table-column fixed prop="giftId" label="编号" width="50">
					</el-table-column>
					<el-table-column fixed prop="userName" label="赠送用户">
						<template slot-scope="scope">
							<span style="color: #4f9dec;cursor: pointer;" @click="updates1(scope.row.userId)">
								{{ scope.row.userName ? scope.row.userName : '未绑定' }}
							</span>
						</template>
					</el-table-column>
					<el-table-column prop="phone" label="赠送用户手机号">
					</el-table-column>
					<el-table-column prop="giftImg" label="图片">
						<template slot-scope="scope">
							　　<img :src="scope.row.giftImg" width="60" height="60" />
						</template>
					</el-table-column>
					<el-table-column prop="giftName" label="名称">
					</el-table-column>
					<el-table-column prop="giftMoney" label="金币">
						<template slot-scope="scope">
							<span style="color: red;">{{scope.row.giftMoney}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="createTime" label="创建时间">
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeLw" @current-change="handleCurrentChangeLw"
						:page-sizes="[10, 20, 30, 40]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next" :total="liwuData.totalCount">
					</el-pagination>
				</div>
			</el-tab-pane>
			<!-- 我的打赏 -->
			<el-tab-pane label="我的打赏" name="dashang">
				<el-table v-loading="tableDataLoading1" :data="dashangData.list">
					<el-table-column fixed prop="giftUserId" label="编号" width="50">
					</el-table-column>
					<el-table-column fixed prop="sendUserName" label="接收用户">
						<template slot-scope="scope">
							<span style="color: #4f9dec;cursor: pointer;" @click="updates1(scope.row.sendUserId)">
								{{ scope.row.sendUserName ? scope.row.sendUserName : '未绑定' }}
							</span>
						</template>
					</el-table-column>
					<el-table-column prop="sendPhone" label="接收用户手机号">
					</el-table-column>
					<el-table-column prop="giftImg" label="图片">
						<template slot-scope="scope">
							　　<img :src="scope.row.giftImg" width="60" height="60" />
						</template>
					</el-table-column>
					<el-table-column prop="giftName" label="名称">
					</el-table-column>
					<el-table-column prop="giftMoney" label="金币">
						<template slot-scope="scope">
							<span style="color: red;">{{scope.row.giftMoney}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="createTime" label="创建时间">
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeDs1" @current-change="handleCurrentChangeDs1"
						:page-sizes="[10, 20, 30, 40]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next" :total="dashangData.totalCount">
					</el-pagination>
				</div>
			</el-tab-pane>



			<!-- 操作日志 -->
			<el-tab-pane label="操作日志" name="caozuo">
				<el-table v-loading="tableDataLoading" :data="tableData.list">
					<el-table-column prop="id" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="operation" label="用户操作" width="100">
					</el-table-column>
					<el-table-column prop="request_uri" label="请求URL" width="200">
						<template slot-scope="scope">
							<el-popover placement="top-start" title="" trigger="hover">
								<div style="display: -webkit-box;-webkit-box-orient: vertical;-webkit-line-clamp: 3;overflow: hidden;max-height:80px;"
									slot="reference">{{scope.row.request_uri}}</div>
								<div style="width: 300px;word-break: break-all;">{{scope.row.request_uri}}</div>
							</el-popover>
						</template>
					</el-table-column>
					<el-table-column prop="request_method" label="请求方式" width="130">
					</el-table-column>
					<el-table-column prop="requestParams" label="请求参数" width="200">
						<template slot-scope="scope">
							<el-popover placement="top-start" title="" trigger="hover">
								<div style="display: -webkit-box;-webkit-box-orient: vertical;-webkit-line-clamp: 3;overflow: hidden;max-height:80px;"
									slot="reference">{{scope.row.requestParams}}</div>
								<div style="width: 300px;word-break: break-all;">{{scope.row.requestParams}}</div>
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
								<div style="display: -webkit-box;-webkit-box-orient: vertical;-webkit-line-clamp: 3;overflow: hidden;max-height:80px;"
									slot="reference">{{scope.row.userAgent}}</div>
								<div style="width: 300px;word-break: break-all;">{{scope.row.userAgent}}</div>
							</el-popover>
						</template>
					</el-table-column>
					<el-table-column prop="createTime" label="操作时间" width="160">
					</el-table-column>
					<el-table-column prop="status" label="状态" width="100">
						<template slot-scope="scope">
							<div style="color: #13ce66;" v-if="scope.row.status==1">操作成功</div>
							<div style="color: #ff4949;" v-else>失败</div>
						</template>
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeCzrz" @current-change="handleCurrentChangeCzrz"
						:page-sizes="[10, 15, 20, 25]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next,jumper" :total="tableData.total">
					</el-pagination>
				</div>
			</el-tab-pane>


			<!-- 添加修改地址 -->
			<el-dialog :title="titles" :visible.sync="dialogFormVisibleDz" center>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">收货人：</span>
					<el-input v-model="consignee" style="width:45%;" placeholder="请输入收货人"></el-input>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">电话：</span>
					<el-input v-model="mobile" style="width:45%;" type="number" min="0" placeholder="请输入电话"></el-input>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">城市：</span>
					<el-cascader style="width:45%;" size="large" :options="options" ref="cascaderAddrDz"
						v-model="storeAddress" :placeholder="storeAddre" @change="handleChangeDz" :value="storeAddre">
					</el-cascader>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">地址：</span>
					<el-input v-model="detail" style="width:45%;" placeholder="请输入详细地址"></el-input>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">是否默认：</span>
					<el-radio-group v-model="isDefault">
						<el-radio :label="1">默认</el-radio>
						<el-radio :label="2">不默认</el-radio>
					</el-radio-group>
				</div>
				<!-- <div>
          <div id="container" style="width:80%;height:500px;margin-left: 10%;"></div>
        </div> -->
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisibleDz = false">取 消</el-button>
					<el-button type="primary" @click="addmissionNoticeTo()">确 定</el-button>
				</div>
			</el-dialog>
			<!-- 不可提现添加金额 -->
			<el-dialog title="修改金额" :visible.sync="dialogFormVisible1" center>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">修改类型：</span>
					<el-radio-group v-model="type">
						<el-radio :label="1">添加</el-radio>
						<el-radio :label="2">减少</el-radio>
					</el-radio-group>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">金额：</span>
					<el-input style="width:50%;" v-model="money" type="number" :min="0" :max="100" :controls="false"
						placeholder="请输入金额"></el-input>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisible1 = false">取 消</el-button>
					<el-button type="primary" @click="StairNoticeTo1()">确 定</el-button>
				</div>
			</el-dialog>
			<!-- 修改年龄 -->
			<el-dialog :title="titles" :visible.sync="dialogFormVisible2" center>
				<div style="margin-bottom: 10px;" v-if="titles =='个人简介'">
					<span style="width: 200px;display: inline-block;text-align: right;">{{titles}}：</span>
					<el-checkbox-group v-model="age" size="small" style="margin-left: 210px;">
						<el-checkbox v-for="(item,index) in jjList" :key="index" :label="item" border
							style="margin: 3px;"></el-checkbox>
					</el-checkbox-group>
					<!-- <el-input style="width:50%;" v-model="age" :controls="false" :placeholder="titles"></el-input> -->
				</div>
				<div style="margin-bottom: 10px;display:flex;flex-direction: row;flex-wrap: wrap;"
					v-else-if="titles=='相册'">
					<span style="width: 200px;display: inline-block;text-align: right;">相册：</span>
					<div class="imgs" v-for="(item,index) in lifePhoto" :key="index">
						<img width="100%" class="images" height="100%" :src="item" alt="">
						<span class="dels">
							<i class="el-icon-delete" @click="clear2(index)"></i>
						</span>
					</div>
					<div class="imgs" style="">
						<el-upload :action="$http.adornUrlUp('alioss/upload')" list-type="picture-card"
							:show-file-list="false" :on-success="handleUploadSuccess4" :on-progress="onprogress2">
							<el-progress v-if="percentage2>0 && percentage2<100" type="circle"
								:percentage="percentage2"></el-progress>
							<i v-else class="el-icon-plus"></i>
						</el-upload>
					</div>
				</div>
				<div style="margin-bottom: 10px;" v-if="titles=='次数'||titles=='门票'">
					<span style="width: 200px;display: inline-block;text-align: right;">修改类型：</span>
					<el-radio-group v-model="type">
						<el-radio :label="1">添加</el-radio>
						<el-radio :label="2">减少</el-radio>
					</el-radio-group>
				</div>
				<div style="margin-bottom: 10px;display:flex;flex-direction: row;flex-wrap: wrap;" v-if="titles=='次数'">
					<span style="width: 200px;display: inline-block;text-align: right;">次数：</span>
					<el-input style="width:50%;" v-model="age" :controls="false" :placeholder="titles"></el-input>
				</div>
				<div style="margin-bottom: 10px;display:flex;flex-direction: row;flex-wrap: wrap;"
					v-else-if="titles=='代理区域'">
					<span style="width: 200px;display: inline-block;text-align: right;">代理区域：</span>
					<el-cascader style="width:50%" :options="options2" ref="cascaderAddrDl" change-on-select
						v-model="storeAddress" :placeholder="storeAddre" @change="handleChangeD55" :value="storeAddre">
					</el-cascader>
					<el-button size="mini" style="color: #4f9dec;background: #fff;border: none;"
						@click="qingkong()">清空</el-button>
				</div>
				<div style="margin-bottom: 10px;display:flex;flex-direction: row;flex-wrap: wrap;"
					v-else-if="titles=='限制区域'">
					<span style="width: 200px;display: inline-block;text-align: right;">限制区域：</span>
					<el-cascader style="width:50%" size="large" :options="options" ref="cascaderAddr55"
						v-model="storeAddress" :placeholder="storeAddre" @change="handleChange55" :value="storeAddre">
					</el-cascader>
					<el-button size="mini" style="color: #4f9dec;background: #fff;border: none;"
						@click="qingkong()">清空</el-button>
				</div>
				<div style="margin-bottom: 10px;" v-else>
					<span style="width: 200px;display: inline-block;text-align: right;">{{titles}}：</span>
					<el-input style="width:50%;" v-model="age" :controls="false" :placeholder="titles"></el-input>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisible2 = false">取 消</el-button>
					<el-button type="primary" @click="StairNoticeTo4()">确 定</el-button>
				</div>
			</el-dialog>
			<!-- 修改手机号 -->
			<el-dialog title="修改手机号" :visible.sync="dialogFormVisible6" center>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">手机号：</span>
					<el-input style="width:50%;" v-model="phones" :controls="false" placeholder="请输入手机号"></el-input>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisible6 = false">取 消</el-button>
					<el-button type="primary" @click="StairNoticeTo6()">确 定</el-button>
				</div>
			</el-dialog>
			<!-- 修改年龄 -->
			<el-dialog title="修改自动回复" :visible.sync="dialogFormVisible5" center>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">自动回复：</span>
					<el-input style="width:50%;" v-model="msg" type="text" placeholder="请输入自动回复"></el-input>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisible5 = false">取 消</el-button>
					<el-button type="primary" @click="StairNoticeTo3()">确 定</el-button>
				</div>
			</el-dialog>
			<!-- 聊天内容 -->
			<el-dialog title="聊天内容" :visible.sync="dialogFormVisible4" center>
				<el-table v-loading="tableDataLoading1" :data="pinglunDatas.list">
					<el-table-column prop="chatContentId" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="userName" label="用户昵称">
						<template slot-scope="scope">
							<div style="color: #4f9dec;cursor: pointer;" @click="updates(scope.row)">
								{{scope.row.userName ? scope.row.userName : '未绑定'}}
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="avatar" label="用户头像">
						<template slot-scope="scope">
							<div v-if="scope.row.avatar == null || scope.row.avatar == ''">
								暂无图片
							</div>
							<div v-else>
								<el-popover placement="top-start" title="" trigger="hover">
									<img style="width: 50px; height: 50px" :src="scope.row.avatar" alt=""
										slot="reference">
									<img style="width: 200px; height: 200px" :src="scope.row.avatar" alt="">
								</el-popover>
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="content" label="信息内容" width="280">
						<template slot-scope="scope">
							<div v-if="scope.row.messageType==1" class="html1" v-html="scope.row.content"></div>
							<div v-if="scope.row.messageType==2">
								<el-popover placement="top-start" title="" trigger="hover">
									<img style="width: 50px; height: 50px" :src="scope.row.content" alt=""
										slot="reference">
									<img style="width: 200px; height: 200px" :src="scope.row.content" alt="">
								</el-popover>
							</div>
							<div v-if="scope.row.messageType==3">
								<audio :src="scope.row.content" type="audio/wav" controls="controls"></audio>
							</div>
							<div v-if="scope.row.messageType==4">
								<el-popover placement="top-start" title="" trigger="hover">
									<img style="width: 50px; height: 50px"
										:src="$http.adornUrl('emoji/'+scope.row.content)" alt=""
										slot="reference">
									<img style="width: 200px; height: 200px"
										:src="$http.adornUrl('emoji/'+scope.row.content)" alt="">
								</el-popover>
							</div>
							<div v-if="scope.row.messageType==6">
								<img style="width: 20px;margin-right: 10px;" src="../../assets/img/tonghua.png" alt=""
									slot="reference">语音通话
							</div>
							<div v-if="scope.row.messageType==5">
								<img style="width: 20px;margin-right: 10px;" src="../../assets/img/shipun.png" alt=""
									slot="reference">视频通话
							</div>
							<div v-if="scope.row.messageType==7">
								<div>
									<div>礼物名称：{{scope.row.content.giftName}}</div>
									<div>礼物图片：<img style="width: 30px;margin-right: 10px;"
											:src="scope.row.content.giftImg" alt=""></div>
								</div>
							</div>
							<div v-if="scope.row.messageType==8">
								<div>自己微信号：{{scope.row.content}}</div>
								<div v-if="scope.row.wxStatus==2">对方微信号：{{scope.row.byContent}}</div>
							</div>
							<div v-if="scope.row.messageType==9">
								消息通知
							</div>
						</template>
					</el-table-column>
					<!-- <el-table-column prop="payMoney" label="价格">
					</el-table-column> -->
					<el-table-column prop="voiceLength" label="通话时长(秒)" width="80">
					</el-table-column>
					<el-table-column prop="createTime" label="创建时间" width="150">
					</el-table-column>
					<!-- <el-table-column prop="contentCount" label="用户是否删除" width="100">
						<template slot-scope="scope">
							<span style="color: #ff4949;" v-if="scope.row.isDelete==1 ">用户已删除</span>
							<span v-else>否</span>
						</template>
					</el-table-column> -->
					<el-table-column prop="videoStatus" label="通话状态" width="100">
						<template slot-scope="scope">
							<span v-if="scope.row.videoStatus == 1 ">申请中</span>
							<span v-if="scope.row.videoStatus == 2 ">通话中</span>
							<span v-if="scope.row.videoStatus == 3 ">已取消</span>
							<span v-if="scope.row.videoStatus == 4 ">已拒绝</span>
							<span v-if="scope.row.videoStatus == 5 ">已结束</span>
						</template>
					</el-table-column>
					<el-table-column prop="wxStatus" label="微信号交换状态" width="100">
						<template slot-scope="scope">
							<span v-if="scope.row.wxStatus == 1 ">申请中</span>
							<span v-if="scope.row.wxStatus == 2 ">通过</span>
							<span v-if="scope.row.wxStatus == 3 ">拒绝</span>
							<span v-if="scope.row.wxStatus == 4 ">回复微信</span>
						</template>
					</el-table-column>
					<el-table-column prop="createTime" label="创建时间" width="150">
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeLtnr" @current-change="handleCurrentChangeLtnr"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit1" :current-page="page1"
						layout="total,sizes, prev, pager, next" :total="pinglunDatas.totalCount">
					</el-pagination>
				</div>
			</el-dialog>
			<!-- 评论内容 -->
			<el-dialog title="评论内容" :visible.sync="dialogFormVisiblePlt" center>
				<el-table v-loading="tableDataLoading1" :data="pinglunDatas.content">
					<el-table-column fixed prop="commentId" label="编号" width="80"></el-table-column>
					<el-table-column prop="nickName" label="评论用户" width="100">
					</el-table-column>
					<el-table-column prop="imageUrl" label="用户头像" width="100">
						<template slot-scope="scope">
							<img :src="scope.row.imageUrl" alt="" width="80px" height="80">
						</template>
					</el-table-column>
					<el-table-column prop="content" label="评论内容">
					</el-table-column>
					<!-- <el-table-column prop="province" label="省份" width="100">
					</el-table-column> -->
					<el-table-column prop="goodCount" label="点赞次数" width="80"></el-table-column>
					<el-table-column prop="goodNum" label="虚拟点赞次数" width="100">
						<template slot-scope="scope">
							<div>{{scope.row.goodNum?scope.row.goodNum:0}}</div>
						</template>
					</el-table-column>
					<el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeDtplt" @current-change="handleCurrentChangeDtplt"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit1" :current-page="page1"
						layout="total,sizes, prev, pager, next" :total="pinglunDatas.totalElements">
					</el-pagination>
				</div>
			</el-dialog>
			<!-- 添加/修改常用语 -->
			<el-dialog :title="title2" :visible.sync="dialogFormVisible3" center>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">常用语：</span>
					<el-input style="width:50%;" v-model="contents" type="text" placeholder="请输入常用语"></el-input>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisible3 = false">取 消</el-button>
					<el-button type="primary" @click="addGuanjianci()">确 定</el-button>
				</div>
			</el-dialog>
			<!-- 修改比例 -->
			<el-dialog :title="titleBl" :visible.sync="dialogFormVisible9" center>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;"
						v-if="titleBl=='公会编号'">公会编号：</span>
					<span style="width: 200px;display: inline-block;text-align: right;" v-else>比例：</span>
					<el-input style="width:50%;" v-model="proportion" type="number" :min="0" :controls="false"
						:placeholder="titleBl"></el-input>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisible9 = false">取 消</el-button>
					<el-button type="primary" @click="StairNoticeToY()">确 定</el-button>
				</div>
			</el-dialog>
			<!-- 修改邀请人邀请码 -->
			<el-dialog title="修改邀请人邀请码" :visible.sync="dialogFormVisible8" center>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">邀请人邀请码：</span>
					<el-input style="width:50%;" v-model="phones" :controls="false" placeholder="请输入邀请人邀请码"></el-input>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisible8 = false">取 消</el-button>
					<el-button type="primary" @click="StairNoticeTo7()">确 定</el-button>
				</div>
			</el-dialog>
			<!-- 修改邀请码 -->
			<el-dialog title="修改邀请码" :visible.sync="dialogFormVisibleYqm" center>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">邀请码：</span>
					<el-input style="width:50%;" v-model="age" type="text" :controls="false" placeholder="请输入邀请码">
					</el-input>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisibleYqm = false">取 消</el-button>
					<el-button type="primary" @click="StairNoticeToYqm()">确 定</el-button>
				</div>
			</el-dialog>

			<!-- 修改头像 -->
			<el-dialog :title="titles" :visible.sync="dialogFormVisibleTx" center>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">图片：</span>
					<div style="display: inline-block;">
						<el-upload class="avatar-uploader" v-model="phones"
							style=" width:148px;height:148px;border: 1px dashed #c0ccda;border-radius: 6px;text-align: center;line-height: 148px;"
							:action="$http.adornUrlUp('alioss/upload')" :show-file-list="false"
							:on-success="handleAvatarSuccess5">
							<img v-if="phones" :src="phones" class="avatar" style="width: 148px;height: 148px;" />
							<i v-else class="el-icon-plus avatar-uploader-icon"
								style="font-size: 28px;color: #8c939d"></i>
						</el-upload>
					</div>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisibleTx = false">取 消</el-button>
					<el-button type="primary" @click="StairNoticeToTx()">确 定</el-button>
				</div>
			</el-dialog>
			<!-- 修改昵称 -->
			<el-dialog title="修改昵称" :visible.sync="dialogFormVisibleName" center>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">昵称：</span>
					<el-input style="width:50%;" v-model="phones" type="text" placeholder="请输入昵称"></el-input>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisibleName = false">取 消</el-button>
					<el-button type="primary" @click="StairNoticeToName()">确 定</el-button>
				</div>
			</el-dialog>
			<el-dialog title="修改认证信息" :visible.sync="dialogFormVisibleR" center>
				<!-- <div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">项目类型：</span>
					<el-select v-model="classifyIds" style="width:50%;margin-left: 10px;">
						<el-option v-for="item in fwData" :key="item.id" :label="item.value" :value="item.id">
						</el-option>
					</el-select>&nbsp;&nbsp;
				</div> -->
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">姓名：</span>
					<el-input style="width:50%;" v-model="name" type="text" placeholder="请输入姓名"></el-input>
				</div>
				<!-- <div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">电话：</span>
					<el-input style="width:50%;" v-model="phone" type="text" placeholder="请输入电话"></el-input>
				</div> -->
				<!-- <div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">性别：</span>
					<el-radio-group v-model="sex">
						<el-radio :label="'1'">男</el-radio>
						<el-radio :label="'2'">女</el-radio>
					</el-radio-group>
				</div> -->
				<!-- <div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">生日：</span>
					<el-date-picker style="width: 50%;" v-model="birth" align="right"
						type="date"  format="yyyy年MM月dd日" value-format="yyyy年MM月dd日" placeholder="选择日期">
					</el-date-picker>&nbsp;&nbsp;&nbsp;
				</div> -->
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">个人简介：</span>
					<el-input style="width:50%;" v-model="details" type="textarea" :rows="3" placeholder="请输入个人简介">
					</el-input>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">身份证号：</span>
					<el-input style="width:50%;" v-model="idNumber" type="text" placeholder="请输入身份证号"></el-input>
				</div>
				<!-- <div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">头像：</span>
					<div style="display: inline-block;">
						<el-upload class="avatar-uploader" v-model="avatar"
							:action="$http.adornUrlUp('alioss/upload')" :show-file-list="false"
							:on-success="handleAvatarSuccessRz">
							<img v-if="avatar" :src="avatar" class="avatar"
								style="width: 148px;height: 148px;" />
							<i v-else class="el-icon-plus avatar-uploader-icon" style="font-size: 28px;color: #8c939d"></i>
						</el-upload>
					</div>
				</div> -->
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">身份证正面图：</span>
					<div
						style=" width:148px;height:148px;border: 1px dashed #c0ccda;border-radius: 6px;text-align: center;line-height: 148px;display: inline-block;">
						<el-upload class="avatar-uploader" v-model="front" :action="$http.adornUrlUp('alioss/upload')"
							:show-file-list="false" :on-success="handleAvatarSuccess1">
							<img v-if="front" :src="front" class="avatar" style="width: 148px;height: 148px;" />
							<i v-else class="el-icon-plus avatar-uploader-icon"
								style="font-size: 28px;color: #8c939d"></i>
						</el-upload>
					</div>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">身份证反面图：</span>
					<div
						style=" width:148px;height:148px;border: 1px dashed #c0ccda;border-radius: 6px;text-align: center;line-height: 148px;display: inline-block;">
						<el-upload class="avatar-uploader" v-model="back" :action="$http.adornUrlUp('alioss/upload')"
							:show-file-list="false" :on-success="handleAvatarSuccess2">
							<img v-if="back" :src="back" class="avatar" style="width: 148px;height: 148px;" />
							<i v-else class="el-icon-plus avatar-uploader-icon"
								style="font-size: 28px;color: #8c939d"></i>
						</el-upload>
					</div>
				</div>
				<div style="margin-bottom: 10px;display:flex;flex-direction: row;flex-wrap: wrap;">
					<span style="width: 200px;display: inline-block;text-align: right;">技能图：</span>
					<div class="imgs" v-for="(item,index) in skillImg" :key="index">
						<img width="100%" class="images" height="100%" :src="item" alt="">
						<span class="dels">
							<i class="el-icon-delete" @click="clear1(index)"></i>
						</span>
					</div>
					<div class="imgs" style="">
						<el-upload :action="$http.adornUrlUp('alioss/upload')" list-type="picture-card"
							:show-file-list="false" :on-success="handleUploadSuccess3" :on-progress="onprogress1">
							<el-progress v-if="percentage1>0 && percentage1<100" type="circle"
								:percentage="percentage1"></el-progress>
							<i v-else class="el-icon-plus"></i>
						</el-upload>
					</div>
				</div>
				<div style="margin-bottom: 10px;display:flex;flex-direction: row;flex-wrap: wrap;">
					<span style="width: 200px;display: inline-block;text-align: right;">生活照：</span>
					<div class="imgs" v-for="(item,index) in lifePhoto" :key="index">
						<img width="100%" class="images" height="100%" :src="item" alt="">
						<span class="dels">
							<i class="el-icon-delete" @click="clear2(index)"></i>
						</span>
					</div>
					<div class="imgs" style="">
						<el-upload :action="$http.adornUrlUp('alioss/upload')" list-type="picture-card"
							:show-file-list="false" :on-success="handleUploadSuccess4" :on-progress="onprogress2">
							<el-progress v-if="percentage2>0 && percentage2<100" type="circle"
								:percentage="percentage2"></el-progress>
							<i v-else class="el-icon-plus"></i>
						</el-upload>
					</div>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisibleR = false">取 消</el-button>
					<el-button type="primary" @click="refusetoUp()">确 定</el-button>
				</div>
			</el-dialog>
			<!-- 报名列表 -->
			<el-dialog title="报名列表" :visible.sync="dialogFormVisibleBm" center width="80%">
				<el-table width="780px" v-loading="tableDataLoading4" :data="baomingData.list">
					<el-table-column label="编号" prop="activityApplyId" width="80">
					</el-table-column>
					<el-table-column prop="nickName" label="昵称">
						<template slot-scope="scope">
							<span
								v-if="scope.row.activity">{{scope.row.activity.userEntity? scope.row.activity.userEntity.userName : '未绑定'}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="phone" label="手机号">
						<template slot-scope="scope">
							<span
								v-if="scope.row.activity">{{scope.row.activity.userEntity? scope.row.activity.userEntity.phone : '未绑定'}}</span>
						</template>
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
							　<span
								style="color: red;cursor: pointer;">{{scope.row.pingMoney?scope.row.pingMoney:'0'}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="createTime" label="创建时间">
					</el-table-column>
					<el-table-column prop="runDistances" label="运动距离">
					</el-table-column>
					<el-table-column prop="reviveNum" label="复活次数">
					</el-table-column>
					<el-table-column label="状态" width="120">
						<template slot-scope="scope">
							<span v-if="scope.row.status==1" style="color: #f56c6c;">已报名</span>
							<span v-if="scope.row.status==2" style="color: #4f9dec;">游戏中</span>
							<span v-if="scope.row.status==3" style="color: #f56c6c;">已结束</span>
							<span v-if="scope.row.status==4" style="color: chocolate;">已签到</span>
							<span v-if="scope.row.status==5" style="color: #999;">已取消</span>
						</template>
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeBm" @current-change="handleCurrentChangeBm"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="limitB" :current-page="pageB"
						layout="total,sizes, prev, pager, next,jumper" :total="baomingData.totalCount">
					</el-pagination>
				</div>
			</el-dialog>
			<!-- 签到列表 -->
			<el-dialog title="签到列表" :visible.sync="dialogFormVisibleQd" center width="80%">
				<el-table v-loading="tableDataLoading" :data="baomingData.records">
					<el-table-column prop="id" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="userName" label="签到用户">
						<template slot-scope="scope">
							　<span v-if="scope.row.userName" style="color: #4f9dec;cursor: pointer;"
								@click="updates1(scope.row.userId)">
								{{scope.row.userName? scope.row.userName : '未绑定'}}
							</span>
						</template>
					</el-table-column>
					<el-table-column prop="phone" label="手机号">
					</el-table-column>
					<el-table-column prop="title" label="活动名称">
					</el-table-column>
					<el-table-column prop="createAt" label="签到时间">
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeQd" @current-change="handleCurrentChangeQd"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next,jumper" :total="baomingData.total">
					</el-pagination>
				</div>
			</el-dialog>
			<!-- 活动相册  -->
			<el-dialog title="活动相册" :visible.sync="dialogFormVisibleXc" center width="80%">
				<el-table v-loading="tableDataLoadingB" :data="baomingData.list">
					<el-table-column prop="activityPhotoId" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="userName" label="上传用户" width="120">
						<template slot-scope="scope">
							　<span v-if="scope.row.userName" style="color: #4f9dec;cursor: pointer;"
								@click="updates1(scope.row.userId)">
								{{scope.row.userName? scope.row.userName : '未绑定'}}
							</span>
						</template>
					</el-table-column>
					<el-table-column prop="phone" label="手机号" width="120">
					</el-table-column>
					<el-table-column prop="photo" label="上传图片">
						<template slot-scope="scope">
							<div v-if="scope.row.photo">
								<div v-for="(item,index) in scope.row.photo.split(',')" :key="index"
									style="display: inline-block; margin: 3px;">
									<el-popover placement="top-start" title="" trigger="hover">
										<img style="width: 50px; height: 50px" :src="item" alt="" slot="reference">
										<img style="width: 300px; height: auto" :src="item" alt="">
									</el-popover>
								</div>
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="createTime" label="上传时间" width="160">
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeXc" @current-change="handleCurrentChangeXc"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="limitB" :current-page="pageB"
						layout="total,sizes, prev, pager, next,jumper" :total="baomingData.totalCount">
					</el-pagination>
				</div>
			</el-dialog>
			<!-- 最强数据  -->
			<el-dialog title="最强数据" :visible.sync="dialogFormVisibleZq" center width="80%">
				<div style="margin: 10px;font-size: 18px;font-weight: 600;color: #999;">最强猫王</div>
				<el-table v-loading="tableDataLoadingB" :data="baomingData.maxCat">
					<el-table-column prop="userId" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="userName" label="用户名称" width="120">
						<template slot-scope="scope">
							　<span v-if="scope.row.user" style="color: #4f9dec;cursor: pointer;"
								@click="updates1(scope.row.userId)">
								{{scope.row.user? scope.row.user.userName : '未绑定'}}
							</span>
						</template>
					</el-table-column>
					<el-table-column prop="avatar" label="头像">
						<template slot-scope="scope">
							<div v-if="scope.row.user">
								<div v-for="(item,index) in scope.row.user.avatar.split(',')" :key="index"
									style="display: inline-block; margin: 3px;">
									<el-popover placement="top-start" title="" trigger="hover">
										<img style="width: 50px; height: 50px" :src="item" alt="" slot="reference">
										<img style="width: 300px; height: auto" :src="item" alt="">
									</el-popover>
								</div>
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="counts" label="捕获数量" width="120">
					</el-table-column>
				</el-table>
				<div style="margin: 20px 10px 10px 10px;font-size: 18px;font-weight: 600;color: #999;">最强鼠王</div>
				<el-table v-loading="tableDataLoadingB" :data="baomingData.maxMouse">
					<el-table-column prop="userId" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="userName" label="用户名称" width="120">
						<template slot-scope="scope">
							　<span v-if="scope.row.user" style="color: #4f9dec;cursor: pointer;"
								@click="updates1(scope.row.userId)">
								{{scope.row.user? scope.row.user.userName : '未绑定'}}
							</span>
						</template>
					</el-table-column>
					<el-table-column prop="avatar" label="头像">
						<template slot-scope="scope">
							<div v-if="scope.row.user">
								<div v-for="(item,index) in scope.row.user.avatar.split(',')" :key="index"
									style="display: inline-block; margin: 3px;">
									<el-popover placement="top-start" title="" trigger="hover">
										<img style="width: 50px; height: 50px" :src="item" alt="" slot="reference">
										<img style="width: 300px; height: auto" :src="item" alt="">
									</el-popover>
								</div>
							</div>
						</template>
					</el-table-column>
				</el-table>
				<div style="margin: 20px 10px 10px 10px;font-size: 18px;font-weight: 600;color: #999;">最强跑王</div>
				<el-table v-loading="tableDataLoadingB" :data="baomingData.maxRun">
					<el-table-column prop="userId" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="userName" label="用户名称" width="120">
						<template slot-scope="scope">
							　<span v-if="scope.row.user" style="color: #4f9dec;cursor: pointer;"
								@click="updates1(scope.row.userId)">
								{{scope.row.user? scope.row.user.userName : '未绑定'}}
							</span>
						</template>
					</el-table-column>
					<el-table-column prop="avatar" label="头像">
						<template slot-scope="scope">
							<div v-if="scope.row.user">
								<div v-for="(item,index) in scope.row.user.avatar.split(',')" :key="index"
									style="display: inline-block; margin: 3px;">
									<el-popover placement="top-start" title="" trigger="hover">
										<img style="width: 50px; height: 50px" :src="item" alt="" slot="reference">
										<img style="width: 300px; height: auto" :src="item" alt="">
									</el-popover>
								</div>
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="runDistances" label="运动距离(米)">
					</el-table-column>
				</el-table>
			</el-dialog>
			<!-- 活动聊天内容 -->
			<el-dialog title="活动聊天内容" :visible.sync="dialogFormVisible" center width="80%">
				<div style="margin:2% 0;display: inline-block;">
					<span>内容:</span>
					<el-input style="width: 150px;" @keydown.enter.native="select1" clearable placeholder="请输入聊天内容"
						v-model="content">
					</el-input>
				</div>
				<div style="display: inline-block;">
					<el-button style='margin-left:15px;' size="mini" type="primary" icon="document"
						@click="select1">查询</el-button>
					<el-button style='margin-left:15px;' size="mini" type="primary" icon="document"
						@click="cleans1">重置</el-button>
				</div>
				<el-table v-loading="tableDataLoading" :data="userData.list">
					<el-table-column prop="activityChatContentId" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="userName" label="用户昵称">
						<template slot-scope="scope">
							<div style="color: #4f9dec;cursor: pointer;" @click="updates1(scope.row.userId)">
								{{scope.row.userName ? scope.row.userName : '未绑定'}}
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="title" label="用户头像">
						<template slot-scope="scope">
							<div v-if="scope.row.avatar == null || scope.row.avatar == ''">
								暂无图片
							</div>
							<div v-else>
								<el-popover placement="top-start" title="" trigger="hover">
									<img style="width: 50px; height: 50px" :src="scope.row.avatar" alt=""
										slot="reference">
									<img style="width: 200px; height: 200px" :src="scope.row.avatar" alt="">
								</el-popover>
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="content" label="信息内容" width="280">
						<template slot-scope="scope">
							<div v-if="scope.row.messageType==1" class="html1" v-html="scope.row.content"></div>
							<div v-if="scope.row.messageType==2">
								<el-popover placement="top-start" title="" trigger="hover">
									<img style="width: 50px; height: 50px" :src="scope.row.content" alt=""
										slot="reference">
									<img style="width: 200px; height: 200px" :src="scope.row.content" alt="">
								</el-popover>
							</div>
							<div v-if="scope.row.messageType==3">
								<audio :src="scope.row.content" type="audio/wav" controls="controls"></audio>
							</div>
							<div v-if="scope.row.messageType==4">
								<el-popover placement="top-start" title="" trigger="hover">
									<img style="width: 50px; height: 50px"
										:src="$http.adornUrl('emoji/'+scope.row.content)" alt=""
										slot="reference">
									<img style="width: 200px; height: 200px"
										:src="$http.adornUrl('emoji/'+scope.row.content)" alt="">
								</el-popover>
							</div>
							<!-- <div  v-if="scope.row.messageType==4">
			          <el-popover placement="top-start" title="" trigger="hover">
			            <img style="width: 50px; height: 50px" :src="$http.adornUrl('emoji/'+scope.row.content)" alt="" slot="reference">
			            <img style="width: 200px; height: 200px" :src="$http.adornUrl('emoji/'+scope.row.content)" alt="">
			          </el-popover>
			        </div> -->
						</template>
					</el-table-column>
					<el-table-column prop="contentCount" label="用户是否删除" width="100">
						<template slot-scope="scope">
							<span style="color: #ff4949;" v-if="scope.row.isDelete==1 ">用户已删除</span>
							<span v-else>否</span>
						</template>
					</el-table-column>
					<el-table-column prop="createTime" label="创建时间" width="150">
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeHdlt" @current-change="handleCurrentChangeHdlt"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="limitB" :current-page="pageB"
						layout="total,sizes, prev, pager, next" :total="userData.totalCount">
					</el-pagination>
				</div>
			</el-dialog>
			<!-- 修改信用分 -->
			<el-dialog title="修改信用分" :visible.sync="dialogFormVisibleXyf" center>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">修改类型：</span>
					<el-radio-group v-model="type">
						<el-radio :label="1">添加</el-radio>
						<el-radio :label="2">减少</el-radio>
					</el-radio-group>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">信用分：</span>
					<el-input style="width:50%;" v-model="money" type="number" :min="0" :max="100" :controls="false"
						placeholder="请输入信用分"></el-input>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">理由：</span>
					<el-input style="width:50%;" v-model="content" type="textarea" :rows="4" :controls="false"
						placeholder="请输入理由"></el-input>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisibleXyf = false">取 消</el-button>
					<el-button type="primary" @click="StairNoticeToXyf()">确 定</el-button>
				</div>
			</el-dialog>
			<!-- 修改密码 -->
			<el-dialog title="修改密码" :visible.sync="dialogFormVisibleMm" center>
				<!-- <div style="margin-bottom: 10px;">
      		<span style="width: 200px;display: inline-block;text-align: right;">邮箱账号：</span>
      		{{emailU}}
      	</div> -->
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">新密码：</span>
					<el-input style="width:50%;" v-model="age" type="text" :controls="false"
						placeholder="请输入密码"></el-input>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisibleMm = false">取 消</el-button>
					<el-button type="primary" @click="mmNoticeTo()">确 定</el-button>
				</div>
			</el-dialog>
			<!-- 修改青少年模式密码 -->
			<el-dialog :title="titles" :visible.sync="dialogFormVisibleQsn" center>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">青少年模式密码：</span>
					<el-input style="width:50%;" v-model="contents" type="number" placeholder="请输入青少年模式密码"></el-input>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisibleQsn = false">取 消</el-button>
					<el-button type="primary" @click="mmGuanjianci()">确 定</el-button>
				</div>
			</el-dialog>
			<!-- 修改金币 弹框 -->
			<el-dialog title="修改金币" :visible.sync="dialogFormVisibleJb" center>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">修改类型：</span>
					<el-radio-group v-model="type">
						<el-radio :label="1">添加</el-radio>
						<el-radio :label="2">减少</el-radio>
					</el-radio-group>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">数量：</span>
					<el-input style="width:50%;" v-model="money" type="number" :min="0" :max="100" :controls="false"
						placeholder="请输入数量"></el-input>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisibleJb = false">取 消</el-button>
					<el-button type="primary" @click="StairNoticeToJb()">确 定</el-button>
				</div>
			</el-dialog>
			<el-dialog title="群用户" :visible.sync="dialogFormVisibleMb" center width="80%">
				<div>
					<div style="margin:5px;display: inline-block;">
						<span>用户名称：</span>
						<el-input style="width: 160px;" @keydown.enter.native="shauxinMb" clearable
							placeholder="请输入用户名称" v-model="nickNameT"></el-input>&nbsp;&nbsp;&nbsp;&nbsp;
					</div>
					<div style="margin:5px;display: inline-block;">
						<span>用户手机号：</span>
						<el-input style="width: 160px;" @keydown.enter.native="shauxinMb" clearable
							placeholder="请输入用户手机号" v-model="phoneT"></el-input>&nbsp;&nbsp;&nbsp;&nbsp;
					</div>
					<div style="margin:5px;display: inline-block;">
						<span>性别：</span>
						<el-select v-model="sexT1" placeholder="请选择性别" style="width:150px;" @change="shauxinMb()">
							<el-option v-for="(item,index) in sexlist1" :key="index" :label="item.label"
								:value="item.value">
							</el-option>
						</el-select>
					</div>
					<el-button style='margin: 10px 0;' size="mini" type="primary" plain icon="document"
						@click="shauxinMb">查询</el-button>
					<el-button style='margin: 10px 0;' size="mini" type="primary" plain icon="document"
						@click="clearMb">重置</el-button>
					<el-button style='margin: 10px 0;' :disabled="!isAuth('autonymType:add')" size="mini" type="primary"
						icon="document" @click="amendBannerMb()">添加</el-button>

				</div>
				<el-table v-loading="tableDataLoadingMb" :data="tableDataQyh.list">
					<el-table-column fixed prop="userId" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="id" label="ID">
					</el-table-column>
					<el-table-column prop="nickName" label="用户名称">
						<template slot-scope="scope">
							<span style="color: #4f9dec;cursor: pointer;"
								@click="updates(scope.row.userId)">{{ scope.row.nickName?scope.row.nickName:'未绑定' }}</span>
						</template>
					</el-table-column>
					<el-table-column prop="phone" label="用户手机号">
					</el-table-column>
					<el-table-column prop="avatar" label="头像">
						<template slot-scope="scope">
							<div v-if="scope.row.avatar">
								<div v-for="(item,index) in scope.row.avatar.split(',')"
									style="display: inline-block;width: 60px;">
									<el-popover placement="top-start" title="" trigger="hover">
										<img style="width: 50px; height: 50px;margin-bottom: 10px;" :src="item" alt=""
											slot="reference">
										<img style="width: 300px; height: auto" :src="item" alt="">
									</el-popover>
								</div>
							</div>
							<div v-else>暂无图片</div>
						</template>
					</el-table-column>
					<el-table-column prop="sex" label="性别" width="80">
						<template slot-scope="scope">
							<span v-if="scope.row.sex===1" style="color: #13ce66;">男</span>
							<span v-if="scope.row.sex===2" style="color: #ff4949;">女</span>
						</template>
					</el-table-column>
					<el-table-column prop="payTime" label="创建时间">
					</el-table-column>
					<el-table-column label="操作" width="160">
						<template slot-scope="scope">
							<el-button size="mini" type="danger" :disabled="!isAuth('autonymType:delete')"
								style="margin: 3px;" @click="deletesMb(scope.row)">移除
							</el-button>
						</template>
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeMb" @current-change="handleCurrentChangeMb"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="limitMb" :current-page="pageMb"
						layout="total,sizes, prev, pager, next,jumper" :total="tableDataQyh.total">
					</el-pagination>
				</div>
			</el-dialog>
			<el-dialog title="用户列表" :visible.sync="dialogFormVisiblePt" center width="75%">
				<div style="display: inline-block;margin:10px;">
					<span>地区：</span>
					<el-cascader style="width:150px" size="large" :options="optionsT" ref="cascaderAddr1"
						v-model="storeAddressT" :placeholder="storeAddre" @change="handleChange5" :value="storeAddre">
					</el-cascader>
				</div>
				<div style="margin:10px;display: inline-block;">
					<span>性别:</span>
					<el-select v-model="sexT" style="width:150px;margin-left: 10px;" @change="selectUser()">
						<el-option v-for="item in sexList" :key="item.value" :label="item.title" :value="item.id">
						</el-option>
					</el-select>
					<el-button size="mini" type="primary" @click="selectUser()">查询</el-button>
					<el-button size="mini" type="primary" @click="clearUser()">重置</el-button>
				</div>
				<el-table v-loading="tableDataLoadingPt" :data="tableDataUder.list" height="600px">
					<el-table-column fixed prop="userId" label="编号"></el-table-column>
					<el-table-column fixed prop="userName" label="昵称" width="150">
						<template slot-scope="scope">
							<span style="color: #f56c6c;"
								@click="updates(scope.row.userId)">{{ scope.row.userName ? scope.row.userName : '未绑定' }}</span>
						</template>
					</el-table-column>
					<el-table-column label="图像">
						<template slot-scope="scope">
							<img v-if="scope.row.avatar==null||scope.row.avatar==''" src="../../assets/img/avatar.png"
								alt="" width="40" height="40">
							<img v-else :src="scope.row.avatar" alt="" width="40" height="40">
						</template>
					</el-table-column>
					<el-table-column prop="sex" label="性别">
						<template slot-scope="scope">
							<span v-if="scope.row.sex==1">男</span>
							<span v-else-if="scope.row.sex==2">女</span>
							<span v-else>未设置</span>
						</template>
					</el-table-column>
					<el-table-column prop="phone" label="手机号">
						<template slot-scope="scope">
							<span style="color: #4f9dec;cursor: pointer;">
								{{ scope.row.phone ? scope.row.phone : '未绑定' }}
							</span>
						</template>
					</el-table-column>
					<el-table-column label="操作" width="120">
						<template slot-scope="scope">
							<el-button v-if="types==1" size="mini" type="primary"
								@click="xuanze(scope.row)">选择</el-button>
							<el-button v-if="types==2" size="mini" type="primary"
								@click="xuanzeJr(scope.row)">加入</el-button>
						</template>
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeU" @current-change="handleCurrentChangeU"
						:page-sizes="[5, 10, 15, 20]" :page-size="limitU" :current-page="pageU"
						layout="total,sizes, prev, pager, next,jumper" :total="tableDataUder.totalCount">
					</el-pagination>
				</div>
			</el-dialog>
			<!-- //修改邮箱 -->
			<el-dialog title="修改邮箱" :visible.sync="dialogFormVisibleUser" center>
				
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">邮箱：</span>
					<el-input style="width:50%;" v-model="age" :controls="false" placeholder="请输入邮箱"></el-input>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisibleUser = false">取 消</el-button>
					<el-button type="primary" @click="StairNoticeToUp()">确 定</el-button>
				</div>
			</el-dialog>
		</el-tabs>
	</div>
</template>

<script>
	import {
		provinceAndCityData,
		regionData,
		provinceAndCityDataPlus,
		regionDataPlus,
		CodeToText,
		TextToCode
	} from 'element-china-area-data'
	export default {
		data() {
			return {
				state: 0,
				limit: 10,
				page: 1,
				limit1: 10,
				page1: 1,
				userId: '',
				money: '',
				title: '',
				content: '',
				phone: '',
				startTime: '',
				endTime: '',
				invitationCode: '',
				info: {
					stockDate: this.getNowTime(), //日期
				},
				info2: {
					stockDate2: this.getNowTime2(), //日期
				},
				autonymData: {},
				tablemoney: {},
				tablenum: {},
				tableData: {},
				userData: {},
				fangkeData: {},
				withdrawData: {},
				walletData: {},
				walletDataJb: {},
				rechargeData: {},
				fensiData: {},
				guanzhuData: {},
				activeName: 'first',
				dialogFormVisible: false,
				dialogFormVisible1: false,
				dialogFormVisible2: false,
				dialogFormVisible3: false,
				dialogFormVisible4: false,
				dialogFormVisible5: false,
				dialogFormVisible6: false,
				dialogFormVisible8: false,
				dialogFormVisible9: false,
				tableDataLoading: true,
				tableDataLoading1: true,
				dialogFormVisiblePlt: false,
				search: '',
				classifyIds: 0,
				statusId: -1,
				myPhone: '',
				type: '',
				age: '',
				msg: '',
				phones: '',
				chatConversationId: '',
				contents: '',
				guanjianciId: '',
				title2: '添加关键词',
				liaotianData: {},
				guanjianciData: {},
				tuanduiData: {},
				tousuData: {},
				dongtaiData: {},
				dianzanData: {},
				zyllData: {},
				pinglunData: {},
				pinglunDatas: {},
				dashangData: {},
				chuangjainqunData: {},
				tableDataJs: {},
				dailiData: {},
				shulaingData: {},
				shuliangData: {},
				types: 1,
				typesList: [{
						type: 1,
						name: '一级'
					},
					{
						type: 2,
						name: '二级'
					}
				],
				states: 3,
				liwuData: {},
				yuewanData: {},
				texts: '',
				proportion: '',
				userIdss: '',
				titleBl: '修改佣金比例',
				pinglunjiluData: {},
				liuyanData: {},
				dialogFormVisibleTx: false,
				dialogFormVisibleYqm: false,
				dialogFormVisibleName: false,
				// 修改信息
				birth: '',
				classifyIds: '',
				phone: '',
				name: '',
				sex: '',
				idNumber: '',
				front: '',
				back: '',
				avatar: '',
				details: '',
				dialogFormVisibleR: false,
				percentage1: 0,
				percentage2: 0,
				skillImg: [],
				lifePhoto: [],
				pageB: 1,
				limitB: 10,
				baomingData: {},
				dialogFormVisibleBm: false,
				dialogFormVisibleQd: false,
				dialogFormVisibleXc: false,
				tableDataLoadingB: false,
				tableDataLoading4: false,
				titles: '',
				dialogFormVisibleZq: false,
				jjList: [],
				options: regionDataPlus,
				options2: regionDataPlus,
				optionsT: provinceAndCityData,
				storeAddress: [],
				storeAddre: '请选择省市区',
				province: '', //省
				city: '', //市
				district: '', //区

				dialogFormVisibleXyf: false,
				tableDataXyf: {},
				tableDataCs: {},
				tableDataMp: {},
				size1: 10,
				page1: 1,
				emailU: '',
				dialogFormVisibleMm: false,
				tuangouData: {},
				isDefault: 0,
				consignee: '', //收货人
				mobile: '', //电话
				provinces: '', //省市区
				detail: '', //详细地址
				ids: '',
				createAt: '',
				address: '',
				addressId: '',
				city: '',
				district: '',
				dizhiData: [],
				dialogFormVisibleDz: false,
				openValue1: 1,
				closeValue1: 2,
				heimingdanData: {},
				shenqingdanData:{},
				
				dialogFormVisibleQsn: false,
				tablenumNum: {},
				dialogFormVisibleJb: false,
				tableDataLoadingMb: false,
				dialogFormVisibleMb: false,
				pageMb: 1,
				limitMb: 10,
				typeId: '',
				tableDataQyh: {},
				userNameT: '',
				phoneT: '',
				groupNameT: '',
				groupStatusT: '',
				typeIdT: '',
				groupStatuslist: [{
						value: '',
						label: '全部'
					},
					{
						value: 0,
						label: '正常'
					},
					{
						value: 1,
						label: '禁用'
					},
					{
						value: 2,
						label: '过期'
					},
					{
						value: 3,
						label: '人数已达最大'
					},
				],
				typeIdList: [],
				sexT1: '',
				nickNameT: '',
				sexlist1: [{
						value: '',
						label: '全部'
					},
					{
						value: 1,
						label: '男'
					},
					{
						value: 2,
						label: '女'
					},
				],

				tableDataUder: {},
				limitU: 10,
				pageU: 1,
				userName: '',
				dialogFormVisiblePt: false,
				tableDataLoadingPt: false,
				sexT: '',
				sexList: [{
						id: '',
						title: '全部'
					},
					{
						id: 1,
						title: '男'
					},
					{
						id: 2,
						title: '女'
					}
				],
				storeAddress: [],
				storeAddressT: [],
				storeAddre: '请选择城市',

				cityT: '',
				provinceT: '',

				tableDataFl: [],
				templatelist: [],
				mobanId: '',
				dialogVisible: false,
				dialogImageUrl: [],
				dialogFormVisibleCs: false,
				types: '',
				content: '',
				tableDataQz: {},
				tableDataDsf: {},
				
				age: '',
				dialogFormVisibleUser: false,

			}
		},
		methods: {
			// 返回上一级
			prev() {
				this.$router.back()
			},
			// 详情跳转
			updates(row) {
				this.$router.push({
					path: '/userDetail1',
					query: {
						userId: row.userId
					}
				})
			},
			// 详情跳转
			updates1(userId) {
				if (userId) {
					this.$router.push({
						path: '/userDetail1',
						query: {
							userId: userId
						}
					})
				}
			},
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
			// tabs切换
			handleClick(tab, event) {
				if (tab._props.label == '用户详情') {
					this.dataSelect()
					this.dataSelectNum()
				}
				if (tab._props.label == '提现记录') {
					this.limit = 10,
						this.page = 1,
						this.withdrawSelect()
				}
				if (tab._props.label == '钱包明细') {
					this.limit = 10
					this.page = 1
					this.walletSelect()
				}
				if (tab._props.label == '金币明细') {
					this.limit = 10
					this.page = 1
					this.walletSelectJb()
				}
				if (tab._props.label == '支付明细') {
					this.limit = 10
					this.page = 1
					this.rechargeSelect()
				}


				if (tab._props.label == '我的扫码') {
					this.limit = 10
					this.page = 1
					this.state = 8
					this.flag = 1
					this.userSelect()
				}
				if (tab._props.label == '我的粉丝') {
					this.limit = 10
					this.page = 1
					this.state = 0
					this.fensiSelect()
				}
				if (tab._props.label == '我的关注') {
					this.limit = 10
					this.page = 1
					this.state = 0
					this.guanzhuSelect()
				}
				if (tab._props.label == '我的被扫码') {
					this.limit = 10
					this.page = 1
					this.state = 8
					this.flag = 1
					this.fangkeSelect()
				}
				if (tab._props.label == '聊天记录') {
					this.limit = 10
					this.page = 1
					this.liaotianSelect()
				}
				if (tab._props.label == '我的常用语') {
					this.limit = 10
					this.page = 1
					this.guanjianciSelect()
				}
				if (tab._props.label == '我的团队') {
					this.limit = 10
					this.page = 1
					this.types = 1
					this.tuanduiSelect()
				}
				if (tab._props.label == '一级收入') {
					this.limit = 10
					this.page = 1
					this.types = 1
					this.tuanduiSelect1()
				}
				if (tab._props.label == '二级收入') {
					this.limit = 10
					this.page = 1
					this.types = 2
					this.tuanduiSelect1()
				}
				if (tab._props.label == '实名认证') {
					this.autonymSelect()
				}
				if (tab._props.label == '我的投诉') {
					this.limit = 10
					this.page = 1
					this.states = 3
					this.tousuSelect()
				}
				if (tab._props.label == '我的消息') {
					this.limit = 10
					this.page = 1
					this.states = 5
					this.tousuSelect()
				}
				if (tab._props.label == '我的订单消息') {
					this.limit = 10
					this.page = 1
					this.states = 4
					this.tousuSelect()
				}
				if (tab._props.label == '我的动态') {
					this.limit = 10,
						this.page = 1,
						this.dongtaiSelect()
				}
				if (tab._props.label == '我的点赞') {
					this.limit = 10,
						this.page = 1,
						this.dianzanSelect()
				}
				if (tab._props.label == '我的评论') {
					this.limit = 10,
						this.page = 1,
						this.pinglunSelect()
				}
				if (tab._props.label == '我上传的活动相片') {
					this.limit = 10,
						this.page = 1,
						this.dashangSelect()
				}
				if (tab._props.label == '我的优惠券') {
					this.limit = 10,
						this.page = 1,
						this.yhqSelect()
				}
				if (tab._props.label == '我的活动') {
					this.limit = 10,
						this.page = 1,
						this.lySelect()
				}
				if (tab._props.label == '我的报名') {
					this.limit = 10
					this.page = 1
					this.yuewanSelect()
				}

				if (tab._props.label == '我的留言') {
					this.limit = 10
					this.page = 1
					this.pinglunjiluSelect()
				}
				if (tab._props.label == '我的动态评论') {
					this.limit = 10
					this.page = 1
					this.dongtaiplSelect()
				}
				if (tab._props.label == '代理统计') {

					this.taskData()
				}
				if (tab._props.label == '信用分明细') {
					this.size1 = 10
					this.page1 = 1
					this.xinyongSelect()
				}
				if (tab._props.label == '次数明细') {
					this.size1 = 10
					this.page1 = 1
					this.cishuSelect()
				}
				if (tab._props.label == '门票明细') {
					this.size1 = 10
					this.page1 = 1
					this.menpiaoSelect()
				}

				if (tab._props.label == '团购订单') {
					this.limit = 10
					this.page = 1
					this.status = 0
					this.tgSelect()
				}
				if (tab._props.label == '用户地址') {
					this.dizhiSelect()
				}


				if (tab._props.label == '资料列表') {
					this.limit = 10
					this.page = 1
					this.state = 0
					this.heimingdanSelect()
				}
				if (tab._props.label == '我的申请') {
					this.limit = 10
					this.page = 1
					this.state = 0
					this.shenqingSelect()
				}

				if (tab._props.label == '主页浏览记录列表') {
					this.limit = 10
					this.page = 1
					this.liulanSelect()
				}
				if (tab._props.label == '我的打赏') {
					this.limit = 10
					this.page = 1
					this.dashangSelect1()
				}
				if (tab._props.label == '我的礼物') {
					this.limit = 10
					this.page = 1
					this.liwuSelect()
				}
				if (tab._props.label == '我创建的群') {
					this.limit = 10
					this.page = 1
					this.chuangjianqunSelect()
				}
				if (tab._props.label == '我加入的群') {
					this.limit = 10
					this.page = 1
					this.jiaruqunSelect()
				}
				if (tab._props.label == '解锁记录') {
					this.limit = 10
					this.page = 1
					this.jiesuoSelect()
				}

				if (tab._props.label == '操作日志') {
					this.limit = 10
					this.page = 1
					this.dataSelectCzrz()
				}
				if (tab._props.label == '我的圈子') {
					this.dataSelectQz()
				}
				if (tab._props.label == '第三方订单') {
					this.dataSelectDsf()
				}



			},
			handleSizeChangeCzrz(val) {
				this.limit = val
				this.dataSelectCzrz()
			},
			handleCurrentChangeCzrz(val) {
				this.page = val
				this.dataSelectCzrz()
			},
			handleSizeChangeSm(val) {
				this.limit = val
				this.userSelect()
			},
			handleCurrentChangeSm(val) {
				this.page = val
				this.userSelect()
			},
			handleSizeChangeTx(val) {
				this.limit = val
				this.withdrawSelect()
			},
			handleCurrentChangeTx(val) {
				this.page = val
				this.withdrawSelect()
			},
			handleSizeChangeQb(val) {
				this.limit = val
				this.walletSelect()
			},
			handleCurrentChangeQb(val) {
				this.page = val
				this.walletSelect()
			},
			handleSizeChangeJb(val) {
				this.limit = val
				this.walletSelectJb()
			},
			handleCurrentChangeJb(val) {
				this.page = val
				this.walletSelectJb()
			},
			handleSizeChangeZf(val) {
				this.limit = val
				this.rechargeSelect()
			},
			handleCurrentChangeZf(val) {
				this.page = val
				this.rechargeSelect()
			},
			handleSizeChangeBsm(val) {
				this.limit = val
				this.fangkeSelect()
			},
			handleCurrentChangeBsm(val) {
				this.page = val
				this.fangkeSelect()
			},
			handleSizeChangeFs(val) {
				this.limit = val
				this.fensiSelect()
			},
			handleCurrentChangeFs(val) {
				this.page = val
				this.fensiSelect()
			},
			handleSizeChangeGz(val) {
				this.limit = val
				this.guanzhuSelect()
			},
			handleCurrentChangeGz(val) {
				this.page = val
				this.guanzhuSelect()
			},
			handleSizeChangeLtjl(val) {
				this.limit = val
				this.liaotianSelect()
			},
			handleCurrentChangeLtjl(val) {
				this.page = val
				this.liaotianSelect()
			},
			handleSizeChangeLtnr(val) {
				this.limit1 = val
				this.neirongSelectLtnr(this.chatConversationId)
			},
			handleCurrentChangeLtnr(val) {
				this.page1 = val
				this.neirongSelectLtnr(this.chatConversationId)
			},
			handleSizeChangeDtplt(val) {
				this.limit1 = val
				this.pinglunSelectsT(this.talkId)
			},
			handleCurrentChangeDtplt(val) {
				this.page1 = val
				this.pinglunSelectsT(this.talkId)
			},
			handleSizeChange13(val) {
				this.limit = val
				this.guanjianciSelect()
			},
			handleCurrentChange13(val) {
				this.page = val
				this.guanjianciSelect()
			},
			handleSizeChangeTd(val) {
				this.limit = val
				this.tuanduiSelect()
			},
			handleCurrentChangeTd(val) {
				this.page = val
				this.tuanduiSelect()
			},
			handleSizeChange15(val) {
				this.limit = val
				this.tuanduiSelect1()
			},
			handleCurrentChange15(val) {
				this.page = val
				this.tuanduiSelect1()
			},
			handleSizeChangeXxts(val) {
				this.limit = val
				this.tousuSelect()
			},
			handleCurrentChangeXxts(val) {
				this.page = val
				this.tousuSelect()
			},
			handleSizeChangeDt(val) {
				this.limit = val
				this.dongtaiSelect()
			},
			handleCurrentChangeDt(val) {
				this.page = val
				this.dongtaiSelect()
			},
			handleSizeChange16(val) {
				this.limit = val
				this.dianzanSelect()
			},
			handleCurrentChange16(val) {
				this.page = val
				this.dianzanSelect()
			},
			handleSizeChangeLl(val) {
				this.limit = val
				this.liulanSelect()
			},
			handleCurrentChangeLl(val) {
				this.page = val
				this.liulanSelect()
			},

			handleSizeChange17(val) {
				this.limit = val
				this.pinglunSelect()
			},
			handleCurrentChange17(val) {
				this.page = val
				this.pinglunSelect()
			},
			handleSizeChangeDs(val) {
				this.limit = val
				this.dashangSelect()
			},
			handleCurrentChangeDs(val) {
				this.page = val
				this.dashangSelect()
			},
			handleSizeChangeLw(val) {
				this.limit = val
				this.lySelect()
			},
			handleCurrentChangeLw(val) {
				this.page = val
				this.lySelect()
			},
			handleSizeChangeYw(val) {
				this.limit = val
				this.yuewanSelect()
			},
			handleCurrentChangeYw(val) {
				this.page = val
				this.yuewanSelect()
			},
			handleSizeChangeZj(val) {
				this.limit = val
				this.zhanjiSelect()
			},
			handleCurrentChangeZj(val) {
				this.page = val
				this.zhanjiSelect()
			},

			handleSizeChangePljl(val) {
				this.limit = val
				this.pinglunjiluSelect()
			},
			handleCurrentChangePljl(val) {
				this.page = val
				this.pinglunjiluSelect()
			},
			handleSizeChangedtpl(val) {
				this.limit = val
				this.dongtaiplSelect()
			},
			handleCurrentChangedtpl(val) {
				this.page = val
				this.dongtaiplSelect()
			},
			handleSizeChangeBm(val) {
				this.limitB = val
				this.baomingSelect()
			},
			handleCurrentChangeBm(val) {
				this.pageB = val
				this.baomingSelect()
			},
			handleSizeChangeQd(val) {
				this.limitB = val
				this.qiandaoSelect()
			},
			handleCurrentChangeQd(val) {
				this.pageB = val
				this.qiandaoSelect()
			},
			handleSizeChangeXc(val) {
				this.limitB = val
				this.xiangceSelect()
			},
			handleCurrentChangeXc(val) {
				this.pageB = val
				this.xiangceSelect()
			},
			handleSizeChangeHdlt(val) {
				this.limitB = val;
				this.neirongSelect(this.activityId)
			},
			handleCurrentChangeHdlt(val) {
				this.pageB = val;
				this.neirongSelect(this.activityId)
			},

			handleCurrentChangeCs(val) {
				this.page1 = val
				this.cishuSelect()
			},
			handleSizeChangeCs(val) {
				this.size1 = val
				this.cishuSelect()
			},
			handleCurrentChangeMp(val) {
				this.page1 = val
				this.menpiaoSelect()
			},
			handleSizeChangeMp(val) {
				this.size1 = val
				this.menpiaoSelect()
			},
			handleSizeChangeXyf(val) {
				this.size1 = val
				this.xinyongSelect()
			},
			handleCurrentChangeXyf(val) {
				this.page1 = val
				this.xinyongSelect()
			},

			handleSizeChangeTg(val) {
				this.limit = val;
				this.tgSelect()
			},
			handleCurrentChangeTg(val) {
				this.page = val;
				this.tgSelect()
			},
			handleSizeChange8(val) {
				this.limit = val
				this.dataSelect()
			},
			handleCurrentChange8(val) {
				this.page = val
				this.dataSelect()
			},
			handleSizeChangeXx(val) {
				this.limit = val
				this.tousuSelect()
			},
			handleCurrentChangeXx(val) {
				this.page = val
				this.tousuSelect()
			},
			handleSizeChangeHmd(val) {
				this.limit = val
				this.heimingdanSelect()
			},
			handleCurrentChangeHmd(val) {
				this.page = val
				this.heimingdanSelect()
			},
			handleSizeChangeSq(val) {
				this.limit = val
				this.shenqingSelect()
			},
			handleSizeChangeSq(val) {
				this.page = val
				this.shenqingSelect()
			},



			handleSizeChangeDs1(val) {
				this.limit = val
				this.dashangSelect1()
			},
			handleCurrentChangeDs1(val) {
				this.page = val
				this.dashangSelect1()
			},
			handleSizeChangeLw(val) {
				this.limit = val
				this.liwuSelect()
			},
			handleCurrentChangeLw(val) {
				this.page = val
				this.liwuSelect()
			},
			handleSizeChangeQn(val) {
				this.limit = val
				this.chuangjianqunSelect()
			},
			handleCurrentChangeQn(val) {
				this.page = val
				this.chuangjianqunSelect()
			},
			handleSizeChangeJr(val) {
				this.limit = val
				this.jiaruqunSelect()
			},
			handleCurrentChangeUr(val) {
				this.page = val
				this.jiaruqunSelect()
			},
			handleSizeChangeJs(val) {
				this.limit = val
				this.jiesuoSelect()
			},
			handleCurrentChangeJs(val) {
				this.page = val
				this.jiesuoSelect()
			},
			handleSizeChangeQz(val) {
				this.limit = val;
				this.dataSelectQz()
			},
			handleCurrentChangeQz(val) {
				this.page = val;
				this.dataSelectQz()
			},
			handleSizeChangeDsf(val) {
				this.limit = val;
				this.dataSelectDsf()
			},
			handleCurrentChangeDsf(val) {
				this.page = val;
				this.dataSelectDsf()
			},

			timeDate2() {
				this.rechargeSelect()
			},
			// 可提现金额
			withdraw(id, val) {
				if (val == 0) {
					this.$message({
						message: '可提现金额为0元',
						type: 'error',
						duration: 1500,
						onClose: () => {
							this.dataSelect()
						}
					})
				} else {
					this.$confirm(`确定要推送提现消息吗?`, '提示', {
						confirmButtonText: '确定',
						cancelButtonText: '取消',
						type: 'warning'
					}).then(() => {
						this.$http({
							url: this.$http.adornUrl(`user/notification/${id}`),
							method: 'post',
							data: this.$http.adornData({})
						}).then(({
							data
						}) => {
							this.$message({
								message: '推送成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dataSelect()
								}
							})
						})
					}).catch(() => {})
				}
			},
			// 不可提现金额支付
			rechargenone() {
				this.dialogFormVisible1 = true
			},
			StairNoticeTo1() {
				let userId = this.$route.query.userId
				if (this.type == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请选择修改类型',
						type: 'warning'
					})
					return
				}
				if (this.money == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入金额',
						type: 'warning'
					})
					return
				}
				this.$http({
					url: this.$http.adornUrl(`user/addCannotMoney/${userId}/${this.money}/${this.type}`),
					method: 'post',
					data: this.$http.adornData({})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.$message({
							message: '修改成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.type = ''
								this.money = ''
								this.dataSelect()
							}
						})
						this.dialogFormVisible1 = false
					} else {
						this.$message.error(data.msg)
					}
				})
			},
			StairNoticeTo4() {
				let userId = this.$route.query.userId
				let datas = {}
				datas.userId = userId
				if (this.titles == '年龄') {
					datas.age = this.age
				}
				if (this.titles == '警告距离（米）') {
					datas.warningDistance = this.age
				}
				if (this.titles == '相册') {
					datas.photo = this.lifePhoto.toString()
				}
				if (this.titles == '个人简介') {
					datas.content = this.age.toString()
				}
				if (this.titles == '次数') {
					datas.num = this.age
					datas.type = this.type
					this.$http({
						url: this.$http.adornUrl('admin/createCountRecord/giveUserCreateCount'),
						method: 'post',
						params: this.$http.adornParams(datas)
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.$message({
								message: '修改成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dialogFormVisible2 = false
									this.dataSelect()
								}
							})
						} else {
							this.$message({
								message: data.msg,
								type: 'warning',
								duration: 1500,
								onClose: () => {}
							})
						}
					})
					return
				}
				if (this.titles == '门票') {
					datas.ticketNum = this.age
					datas.type = this.type
					this.$http({
						url: this.$http.adornUrl('usertickets/edit'),
						method: 'post',
						data: this.$http.adornData(datas)
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.$message({
								message: '修改成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dialogFormVisible2 = false
									this.dataSelect()
								}
							})
						} else {
							this.$message({
								message: data.msg,
								type: 'warning',
								duration: 1500,
								onClose: () => {}
							})
						}
					})
					return
				}
				if (this.titles == '代理区域') {
					datas.agentProvince = this.province
					if (this.city != '全部' && this.city != '') {
						datas.agentCity = this.city
					} else {
						datas.agentCity = ''
						datas.agentDistrict = ''
					}
					if (this.district != '全部' && this.district != '') {
						datas.agentDistrict = this.district
					} else {
						datas.agentDistrict = ''
					}

					this.$http({
						url: this.$http.adornUrl('user/updateAgent'),
						method: 'post',
						params: this.$http.adornParams(datas)
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.$message({
								message: '修改成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dialogFormVisible2 = false
									this.dataSelect()
								}
							})
						} else {
							this.$message({
								message: data.msg,
								type: 'warning',
								duration: 1500,
								onClose: () => {}
							})
						}
					})
					return
				}
				if (this.titles == '限制区域') {
					datas.restrictProvince = this.province
					if (this.city != '全部') {
						datas.restrictCity = this.city
					}
					if (this.district != '全部') {
						datas.restrictDistrict = this.district
					}
					// datas.restrictCity = this.city
					// datas.restrictDistrict = this.district
					this.$http({
						url: this.$http.adornUrl('user/updateRestrict'),
						method: 'post',
						params: this.$http.adornParams(datas)
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.$message({
								message: '修改成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dialogFormVisible2 = false
									this.dataSelect()
								}
							})
						} else {
							this.$message({
								message: data.msg,
								type: 'warning',
								duration: 1500,
								onClose: () => {}
							})
						}
					})
					return
				}
				this.$http({
					url: this.$http.adornUrl('user/updateUserByUserId'),
					method: 'post',
					data: this.$http.adornData(datas)
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.$message({
							message: '修改成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dialogFormVisible2 = false
								this.dataSelect()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {}
						})
					}
				})
			},
			// 更改状态
			stateChange(userId) {
				this.$confirm(`确定要更改用户状态吗?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl(`user/updateUserStatusByUserId?userId=${userId}`),
						method: 'get',
						data: this.$http.adornData({})
					}).then(({
						data
					}) => {
						this.$message({
							message: '修改成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dataSelect()
							}
						})
					})
				}).catch(() => {})
			},
			// 修改性别
			sexChange(userId, sex, index) {
				var datas = {}
				datas.userId = userId
				if (index == 1) {
					var sexs = 1;
					var texts = '确定要更改用户性别吗?'
					if (sex == 1) {
						sexs = 2
					}
					if (sex == 2) {
						sexs = 1
					}
					datas.sex = sexs
				} else if (index == 2) {
					var sexs = 1;
					var texts = '确定要更改用户类型吗?'
					if (sex == 1) {
						sexs = 0
					} else {
						sexs = 1
					}
					datas.consortiaId = sexs
				} else if (index == 6) {
					var sexs = 1;
					var texts = '确定要更改游戏警告状态吗?'
					if (sex == 1) {
						sexs = 0
					} else {
						sexs = 1
					}
					datas.gameWarning = sexs
				} else if (index == 7) {
					var sexs = 1;
					var texts = '确定要更改是否允许创建群的状态吗?'
					if (sex == 1) {
						sexs = 0
					} else {
						sexs = 1
					}
					datas.setupGroup = sexs
				}

				this.$confirm(texts, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('user/updateUserByUserId'),
						method: 'post',
						data: this.$http.adornData(datas)
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							console.log('data', data)
							this.$message({
								message: '修改成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dataSelect()
								}
							})
						} else {
							this.$message({
								message: data.msg,
								type: 'warning',
								duration: 1500,
								onClose: () => {}
							})
						}
					})
				}).catch(() => {})
			},
			ageChange(userId, age, index) {
				if (index == 1) {
					this.titles = '年龄'
					this.age = age
				}
				if (index == 2) {
					this.titles = '警告距离（米）'
					this.age = age
				}
				if (index == 3) {
					this.titles = '相册'
					if (this.tableData.photo) {
						this.lifePhoto = this.tableData.photo.split(',')
					} else {
						this.lifePhoto = []
					}
				}
				if (index == 4) {
					this.age = []
					this.titles = '个人简介'
					if (age) {
						this.age = age.split(',')
					}
					this.xianshi()
				}
				if (index == 5) {
					this.age = ''
					this.type = 1
					this.titles = '次数'
				}
				if (index == 8) {
					this.age = ''
					this.type = 1
					this.titles = '门票'
				}
				if (index == 7) {
					this.titles = '代理区域'
					this.storeAddress = []
					if (age.agentProvince) {
						this.province = age.agentProvince
						this.storeAddre = this.province
					} else {
						this.province = '' //省
					}
					if (age.agentCity) {

						this.city = age.agentCity
						this.storeAddre = this.province + '/' + this.city
					} else {
						this.city = ''
					}
					if (age.agentDistrict) {
						this.district = age.agentDistrict
						this.storeAddre = this.province + '/' + this.city + '/' + this.district
					} else {
						this.district = '' //区
					}

					if (!age.agentProvince && !age.agentCity && !age.agentDistrict) {
						this.storeAddre = '请选择省市区'
						this.province = '' //省
						this.city = ''
						this.district = '' //区
					}
					// console.log("------------"+JSON.stringify(this.options2))


				}
				if (index == 6) {
					this.age = []
					this.titles = '限制区域'
					this.storeAddress = []
					if (age.restrictProvince) {
						this.storeAddre = age.restrictProvince + '/' + age.restrictCity + '/' + age.restrictDistrict
						this.province = age.restrictProvince
						this.city = age.restrictCity
						this.district = age.restrictDistrict
					} else {
						this.storeAddre = '请选择省市区'
						this.province = '' //省
						this.city = ''
						this.district = '' //区

					}
					// console.log("------options------"+JSON.stringify(this.options))
				}
				this.dialogFormVisible2 = true
			},
			// 获取数据列表
			dataSelect() {
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl(`user/${userId}`),
					method: 'get',
					params: this.$http.adornParams({
						// 'userId': userId
					})
				}).then(({
					data
				}) => {
					if (data.code === 0) {
						let returnData = data.data
						this.tablenum = returnData
						this.tablemoney = returnData
						this.tableData = returnData.userEntity
						this.phone = returnData.userEntity.phone
						this.invitationCode = returnData.userEntity.invitationCode
					}
				})
			},
			// 我的扫码数据
			userSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('message/selectActivityMessageList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'userId': userId
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					// for (var i in data.data.list) {
					// 	if (data.data.list[i].orderTaking.homepageImg != '') {
					// 		data.data.list[i].homepageImgs = data.data.list[i].orderTaking.homepageImg.split(',')
					// 	}
					// }
					let returnData = data.data
					this.userData = returnData
				})
			},
			// 获取用户提现记录
			withdrawSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('cash/selectPayDetails'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'userId': userId,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.withdrawData = returnData
				})
			},
			// 获取钱包明细
			walletSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('Details/queryUserMoneyDetails'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'userId': userId
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.walletData = returnData
				})
			},
			// 获取支付明细
			rechargeSelect() {
				if (this.endTime == '') {
					this.endTime = this.info.stockDate
				}
				if (this.startTime == '') {
					this.startTime = this.info2.stockDate2
				}
				let userId = this.$route.query.userId
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('cash/selectUserRechargeByUserId'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'endTime': this.endTime,
						'startTime': this.startTime,
						'userId': userId
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					if (data.code == 0) {
						let returnData = data.data
						this.rechargeData = returnData
					}
					if (data.code == 500) {
						this.$message({
							message: data.msg,
							type: 'error',
							duration: 2500,
							onClose: () => {
								this.tableDataLoading = false
							}
						})
					}
				})
			},

			// 实名认证
			autonymSelect() {
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('student/selectStudentByUserId'),
					method: 'get',
					params: this.$http.adornParams({
						'userId': userId
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.autonymData = returnData
				})
			},
			// 信息数据
			InformationSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl(`information/selectInformationList`),
					method: 'get',
					params: this.$http.adornParams({
						'userId': userId,
						'page': this.page,
						'limit': this.limit,
						'search': this.search,
						'classify': this.classifyIds,
						'status': this.statusId,
						'phone': this.myPhone
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					for (var i in data.data.records) {
						if (data.data.records[i].img) {
							data.data.records[i].imgs = data.data.records[i].img.split(',')
						}
					}
					let returnData = data.data
					this.userData = returnData
				})
			},
			// 查询
			phoneSelect() {
				this.page = 1
				this.InformationSelect()
			},
			// 重置
			cleans2() {
				this.status = -1
				this.classify = 0
				this.phone = ''
				this.search = ''
				this.page = 1
				this.InformationSelect()
			},
			// 我的被扫码
			fangkeSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('message/selectActivityMessageList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'byUserId': userId
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.fangkeData = returnData
				})
			},
			// 我的粉丝
			fensiSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('userFollow/selectFans'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'userId': userId
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.fensiData = returnData
				})
			},
			// 我的关注
			guanzhuSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('userFollow/selectMyFollow'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'userId': userId
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.guanzhuData = returnData
				})
			},
			// 状态
			change(val, userId) {
				this.$http({
					url: this.$http.adornUrl(`user/updateUserStateById?userId=${userId}`),
					method: 'post',
					data: this.$http.adornData({})
				}).then(({
					data
				}) => {
					this.$message({
						message: '操作成功',
						type: 'success',
						duration: 1500,
						onClose: () => {
							this.fangkeSelect()
						}
					})
				})
			},
			//删除足迹
			deleteuser(row) {
				let delid = row.id
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('userBrowse/deleteMyBrowse?id=' + delid),
						method: 'post',
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.$message({
								message: '删除成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.userSelect()
								}
							})
						} else {
							this.$message({
								message: data.msg,
								type: 'warning',
								duration: 1500,
								onClose: () => {}
							})
						}
					})
				})
			},
			// 删除我的被扫码
			deleteuser1(row) {
				let delid = row.id
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('userBrowse/deleteMyVisitor?id=' + delid),
						method: 'post',
						params: this.$http.adornData({
							'id': delid
						})
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.$message({
								message: '删除成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.fangkeSelect()
								}
							})
						} else {
							this.$message({
								message: data.msg,
								type: 'warning',
								duration: 1500,
								onClose: () => {}
							})
						}
					})
				})
			},
			// 关注/取关
			select(row) {
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('userFollow/insert?userId=' + userId + '&followUserId=' + row.userId),
					method: 'post',
					params: this.$http.adornData({})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.fensiSelect()
								this.guanzhuSelect()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {}
						})
					}
				})
			},
			// 我的聊天会话
			liaotianSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('chat/selectChatConversationPage'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'userId': userId,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.liaotianData = returnData;
				})
			},
			// 聊天内容
			complainDetails(row) {
				this.chatConversationId = row.chatConversationId
				this.neirongSelectLtnr(this.chatConversationId)
				this.dialogFormVisible4 = true
			},
			// 获取聊天内容列表
			neirongSelectLtnr(chatConversationId) {
				this.tableDataLoading1 = true
				this.$http({
					url: this.$http.adornUrl('chat/selectChatContent'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page1,
						'limit': this.limit1,
						'chatConversationId': this.chatConversationId
						// 'content': this.content
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading1 = false
					for (var i in data.data.list) {
						if (data.data.list[i].messageType == 7) {
							console.log('aaaaa----', data.data.list[i])
							var a = data.data.list[i].content.toString()
							var b = JSON.parse(a)
							console.log('2222222222', b)
							data.data.list[i].content = b
							console.log('aaaaa', data.data.list[i])
						}
					
					}
					let returnData = data.data;
					this.pinglunDatas = returnData
				})
			},
			// 我的常用语
			guanjianciSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('message/page/20/' + this.page + '/' + this.limit),
					method: 'get',
					params: this.$http.adornParams({
						// 'page': this.page,
						// 'limit': this.limit,
						// 'chatConversationId': this.chatConversationId
						// 'content': this.content
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.guanjianciData = returnData
				})
			},
			// 添加关键词
			add() {
				this.title2 = '添加关键词'
				this.contents = ''
				this.guanjianciId = ''
				this.dialogFormVisible3 = true
			},
			// 修改关键词
			updateGjc(row) {
				this.title2 = '修改关键词'
				this.contents = row.content
				this.guanjianciId = row.id
				this.dialogFormVisible3 = true
			},
			addGuanjianci() {
				var datas = {}
				let userId = this.$route.query.userId
				if (this.guanjianciId == '') {
					var url = 'message/add'
					datas.state = 20
					datas.userId = userId
					datas.content = this.contents
				}
				if (this.guanjianciId != '') {
					var url = 'message/update'
					datas.state = 20
					datas.userId = userId
					datas.content = this.contents
					datas.id = this.guanjianciId
				}
				this.$http({
					url: this.$http.adornUrl(url),
					method: 'post',
					data: this.$http.adornData(datas)
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dialogFormVisible3 = false
								this.guanjianciSelect()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {}
						})
					}
				})
			},
			deletes(row) {
				let userId = this.$route.query.userId
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl(`message/delete/${row.id}`),
						method: 'get',
						params: this.$http.adornParams({})
					}).then(({
						data
					}) => {
						this.$message({
							message: '删除成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.guanjianciSelect()
							}
						})
					})
				})
			},
			// 修改自动回复
			msgChange(userId, msg) {
				this.msg = msg
				this.dialogFormVisible5 = true
			},
			// 更改自动回复
			StairNoticeTo3() {
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('user/updateUserByUserId'),
					method: 'post',
					data: this.$http.adornData({
						'userId': userId,
						'msg': this.msg
					})
				}).then(({
					data
				}) => {
					console.log('data', data)
					this.$message({
						message: '修改成功',
						type: 'success',
						duration: 1500,
						onClose: () => {
							this.dialogFormVisible5 = false
							this.dataSelect()
						}
					})
				})
			},
			// 我的团队
			tuanduiSelect() {
				let userId = this.$route.query.userId
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('Details/selectTeamUserList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'userId': userId,
						'type': this.types
						// 'chatConversationId': this.chatConversationId
						// 'content': this.content
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.tuanduiData = returnData
				})
			},
			// 等级选择事件
			animeDat(state) {
				this.page = 1
				this.tuanduiSelect()
			},
			// 我的团队收入
			tuanduiSelect1() {
				let userId = this.$route.query.userId
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('orders/selectTeamOrdersList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'userId': userId,
						'type': this.types
						// 'chatConversationId': this.chatConversationId
						// 'content': this.content
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.tuanduiData = returnData
				})
			},
			// 我的投诉
			tousuSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('message/selectMessageByUserId'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'state': this.states,
						'userId': userId
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					for (var i in data.data.list) {
						if (data.data.list[i].image) {
							data.data.list[i].image = data.data.list[i].image.split(',')
						}
					}
					let returnData = data.data;
					this.tousuData = returnData;
				})
			},
			// 我的动态
			dongtaiSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('gambit/selectTalkPage'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page - 1,
						'size': this.limit,
						'userId': userId,
						'status': '',
						'byUserId': '',
						'followUserId': ''
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.dongtaiData = returnData.page;
				})
			},
			// 谈论          列表
			talkAbout(row) {
				this.talkId = row.talkId
				this.pinglunSelectsT(row.talkId)
				this.dialogFormVisiblePlt = true
			},
			// 获取动态评论数据
			pinglunSelectsT(talkId) {
				let gambitId = this.$route.query.gambitId
				this.tableDataLoading1 = true
				this.$http({
					url: this.$http.adornUrl('gambit/selectCommentPage'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page1 - 1,
						'size': this.limit1,
						'talkId': talkId
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading1 = false
					let returnData = data.data
					this.pinglunDatas = returnData
				})
			},
			// 删除动态
			advertdeletes(row) {
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl(`gambit/deleteTalkById`),
						method: 'post',
						params: this.$http.adornParams({
							'talkId': row.talkId
						})
					}).then(({
						data
					}) => {
						this.$message({
							message: '删除成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dongtaiSelect()
							}
						})
					})
				})
			},
			// 删除评论
			pldeletes(row) {
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl(`gambit/deleteCommentById`),
						method: 'post',
						params: this.$http.adornParams({
							'commentId': row.commentId
						})
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.$message({
								message: '删除成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.pinglunSelectsT(this.talkId)
								}
							})
						} else {
							this.$message({
								message: data.msg,
								type: 'warning',
								duration: 1500,
								onClose: () => {}
							})
						}
					})
				})
			},
			// 我的点赞
			dianzanSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('gambit/selectTalkPage'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page - 1,
						'size': this.limit,
						'userId': userId,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.dianzanData = returnData.page;
				})
			},
			// 主页浏览记录列表
			liulanSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('message/selectMessageByUserId'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'userId': userId,
						'state': 300
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.zyllData = returnData;
				})
			},

			// 我的评论
			pinglunSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('chat/selectChatConversationPage'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page - 1,
						'limit': this.limit,
						'userId': userId,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.pinglunData = returnData;
				})
			},
			// 我上传的活动相片
			dashangSelect() {
				this.tableDataLoading1 = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('activityPhoto/selectActivityPhotoList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'userName': '',
						'activityName': '',
						'phone': '',
						'userId': userId,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading1 = false
					let returnData = data.data;
					this.dashangData = returnData;
				})
			},
			// 我的活动
			lySelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('activity/selectActivityList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'userName': '',
						'phone': '',
						'status': '',
						'activityName': '',
						'city': '',
						'activityType': '',
						'gameId': '',
						'userId': userId
					})

				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.liwuData = returnData;
				})
			},
			// 我的优惠券
			yhqSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('selfCouponUser/userList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page - 1,
						'size': this.limit,
						'userId': userId,
						'type': 0
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.dashangData = returnData;
				})
			},
			// 修改手机号
			phoneChange(userId, phone) {
				this.phones = phone
				this.dialogFormVisible6 = true
			},
			StairNoticeTo6() {
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('user/updateUserByUserId'),
					method: 'post',
					data: this.$http.adornData({
						'userId': userId,
						'phone': this.phones
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.$message({
							message: '修改成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dialogFormVisible6 = false
								this.dataSelect()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {}
						})
					}
				})
			},
			// 我的报名
			yuewanSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('activityApply/selectActivityApplyList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'userId': userId,
						'status': '',
						'activityId': '',
						'activityName': '',
						'userName': '',
						'phone': '',
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					if (data.data.list.length > 0) {
						for (var i in data.data.list) {
							let payMoney = ''
							let zhiMoney = ''
							let feiMoney = ''
							if (data.data.list[i].payMoney) {
								payMoney = Number(data.data.list[i].payMoney)
							} else {
								payMoney = 0
							}
							if (data.data.list[i].zhiMoney) {
								zhiMoney = Number(data.data.list[i].zhiMoney)
							} else {
								zhiMoney = 0
							}
							if (data.data.list[i].feiMoney) {
								feiMoney = Number(data.data.list[i].feiMoney)
							} else {
								feiMoney = 0
							}
							data.data.list[i].pingMoney = (payMoney - zhiMoney - feiMoney).toFixed(2)
						}
					}
					let returnData = data.data;
					this.yuewanData = returnData;
				})
			},
			// 我的战绩
			zhanjiSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('activityApply/selectActivityApplyList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'userId': userId,
						'status': 10,
						'activityId': '',
						'activityName': '',
						'userName': '',
						'phone': '',
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.yuewanData = returnData;
				})
			},
			// 修改邀请人邀请码
			inviterCodeChange(userId, inviterCode) {
				this.phones = inviterCode
				this.dialogFormVisible8 = true
			},
			StairNoticeTo7() {
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('user/updateUserIntInviterCode'),
					method: 'post',
					params: this.$http.adornParams({
						'userId': userId,
						'inviterCode': this.phones
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.$message({
							message: '修改成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dialogFormVisible8 = false
								this.dataSelect()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {}
						})
					}
				})
			},
			xiugai(rate, text) {
				this.titleBl = '修改佣金比例'
				if (text == 'rate') {
					this.proportion = rate.rate
				}
				if (text == 'zhiRate') {
					this.proportion = rate.zhiRate
				}
				if (text == 'feiRate') {
					this.proportion = rate.feiRate
				}
				if (text == 'agentRate') {
					this.proportion = rate.agentRate
				}
				if (text == 'rate') {
					this.proportion = rate.rate
				}

				if (text == 'consortiaOrdersRate') {
					this.titleBl = '公会订单抽成比例'
					this.proportion = rate.consortiaOrdersRate
				}
				if (text == 'consortiaGiftRate') {
					this.titleBl = '礼物抽成比例'
					this.proportion = rate.consortiaGiftRate
				}
				if (text == 'consortiaNo') {
					this.titleBl = '公会编号'
					this.proportion = rate.consortiaNo
				}
				this.texts = text
				this.userIdss = this.$route.query.userId
				this.dialogFormVisible9 = true
			},
			StairNoticeToY() {
				var datas = {}
				if (this.texts == 'rate') {
					datas.rate = this.proportion
				}
				if (this.texts == 'zhiRate') {
					datas.zhiRate = this.proportion
				}
				if (this.texts == 'feiRate') {
					datas.feiRate = this.proportion
				}
				if (this.texts == 'agentRate') {
					datas.agentRate = this.proportion
				}
				if (this.texts == 'rate') {
					datas.rate = this.proportion
				}


				if (this.texts == 'consortiaOrdersRate') {
					datas.consortiaOrdersRate = this.proportion
				}
				if (this.texts == 'consortiaGiftRate') {
					datas.consortiaGiftRate = this.proportion
				}
				if (this.texts == 'consortiaNo') {
					datas.consortiaNo = this.proportion
					datas.userId = this.userIdss
					this.$http({
						url: this.$http.adornUrl('consortia/updateUserConsortia'),
						method: 'post',
						params: this.$http.adornParams(datas)
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.$message({
								message: '修改成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dialogFormVisible9 = false
									this.dataSelect()
								}
							})
						} else {
							this.$message({
								message: data.msg,
								type: 'warning',
								duration: 1500,
								onClose: () => {}
							})
						}
					})
				} else {
					datas.userId = this.userIdss
					this.$http({
						url: this.$http.adornUrl('user/updateUserByUserId'),
						method: 'post',
						data: this.$http.adornData(datas)
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.$message({
								message: '修改成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dialogFormVisible9 = false
									this.dataSelect()
								}
							})
						} else {
							this.$message({
								message: data.msg,
								type: 'warning',
								duration: 1500,
								onClose: () => {}
							})
						}
					})
				}
			},
			// 我的技能评论
			pinglunjiluSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('leaveMessage/selectLeaveMessageList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'userName': '',
						'phone': '',
						'content': '',
						'startTime': '',
						'endTime': '',
						'isDelete': '',
						'userId': userId,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.liuyanData = returnData;
				})
			},
			// 我的动态评论
			dongtaiplSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('app/gambit/selectCommentPageAdmin'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'userId': userId,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.pinglunjiluData = returnData;
				})
			},
			handleAvatarSuccess5(file, fileList) {
				this.phones = file.data
			},
			// 修改头像
			avatarChange(userId, avatar, index) {
				if (index == 1) {
					this.titles = '修改头像'
				}
				if (index == 2) {
					this.titles = '修改背景图'
				}
				this.phones = avatar
				this.dialogFormVisibleTx = true
			},
			StairNoticeToTx() {
				let userId = this.$route.query.userId
				var datas = {
					userId: userId
				}
				if (this.titles == '修改头像') {
					datas.avatar = this.phones
				}
				if (this.titles == '修改背景图') {
					datas.userBackgroundImage = this.phones
				}
				this.$http({
					url: this.$http.adornUrl('user/updateUserByUserId'),
					method: 'post',
					data: this.$http.adornData(datas)
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.$message({
							message: '修改成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dialogFormVisibleTx = false
								this.dataSelect()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {}
						})
					}
				})
			},
			// 修改昵称
			nameChange(userId, userName) {
				this.phones = userName
				this.dialogFormVisibleName = true
			},
			StairNoticeToName() {
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('user/updateUserByUserId'),
					method: 'post',
					data: this.$http.adornData({
						'userId': userId,
						'userName': this.phones
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.$message({
							message: '修改成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dialogFormVisibleName = false
								this.dataSelect()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {}
						})
					}
				})
			},
			// 修改邀请码弹框
			yqmChange(userId, age) {
				this.age = age
				this.dialogFormVisibleYqm = true
			},
			// 修改邀请码
			StairNoticeToYqm() {
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('user/updateUserByUserId'),
					method: 'post',
					data: this.$http.adornData({
						'userId': userId,
						'invitationCode': this.age
					})
				}).then(({
					data
				}) => {
					console.log('data', data)
					if (data.code == 0) {
						this.$message({
							message: '修改成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dialogFormVisibleYqm = false
								this.dataSelect()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {}
						})
					}
				})
			},
			// 修改实名状态
			shimingChange(userId, isAuthentication, ) {

				if (isAuthentication == 1) {
					this.$confirm(`确定要更改实名状态吗?`, '提示', {
						confirmButtonText: '确定',
						cancelButtonText: '取消',
						type: 'warning'
					}).then(() => {
						this.$http({
							url: this.$http.adornUrl('user/updateUserIsAuthentication'),
							method: 'post',
							data: this.$http.adornData({
								'userId': userId,
							})
						}).then(({
							data
						}) => {
							console.log('data', data)
							if (data.code == 0) {
								this.$message({
									message: '修改成功',
									type: 'success',
									duration: 1500,
									onClose: () => {
										this.dataSelect()
									}
								})
							} else {
								this.$message({
									message: data.msg,
									type: 'warning',
									duration: 1500,
									onClose: () => {}
								})
							}
						})
					}).catch(() => {})
				} else {
					this.birth = ''
					this.ids = ''
					this.classifyIds = ''
					this.name = ''
					this.sex = ''
					this.details = ''
					this.percentage1 = 0
					this.percentage2 = 0
					this.skillImg = []
					this.lifePhoto = []
					this.phone = ''
					this.idNumber = ''
					this.front = ''
					this.avatar = ''
					this.back = ''
					this.userId = userId
					this.dialogFormVisibleR = true
				}

			},
			// 确认修改
			refusetoUp() {
				this.$http({
					url: this.$http.adornUrl('user/updateUserIsAuthentication'),
					method: 'post',
					data: this.$http.adornData({
						'userId': this.userId,
						// 'classifyId': this.classifyIds,
						'name': this.name,
						// 'sex':this.sex,
						// 'address':this.address,
						'lifePhoto': this.lifePhoto.toString(),
						'skillImg': this.skillImg.toString(),
						// 'phone':this.phone,
						'details': this.details,
						'idNumber': this.idNumber,
						'front': this.front,
						// 'avatar':this.avatar,
						'back': this.back,
						'birth': this.birth,
						'id': this.ids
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
								this.dialogFormVisibleR = false
								this.dataSelect()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {}
						})
					}
				})
			},
			// 上传
			handleAvatarSuccess1(file, fileList) {
				this.front = file.data
			},
			handleAvatarSuccess2(file, fileList) {
				this.back = file.data
			},
			handleAvatarSuccessRz(file, fileList) {
				this.avatar = file.data
			},
			handleUploadSuccess3(file, fileList) {
				this.skillImg.push(file.data)
				console.log('this.contentImg', this.skillImg)
			},
			onprogress1(event, file, fileList) {
				console.log('详情图上传进度', parseInt(event.percent))
				this.percentage1 = parseInt(event.percent)
			},
			handleUploadSuccess4(file, fileList) {
				this.lifePhoto.push(file.data)
				console.log('this.contentImg', this.lifePhoto)
			},
			onprogress2(event, file, fileList) {
				console.log('event, file, fileList', parseInt(event.percent))
				this.percentage2 = parseInt(event.percent)
			},
			// 删除
			clear1(index) {
				this.skillImg.splice(index, 1);
			},
			clear2(index) {
				this.lifePhoto.splice(index, 1);
			},
			// 报名列表弹框
			shenhe(row) {
				this.activityId = row.activityId
				this.pageB = 1
				this.dialogFormVisibleBm = true
				this.baomingSelect()
			},
			// 获取报名列表
			baomingSelect() {
				this.$http({
					url: this.$http.adornUrl('activityApply/selectActivityApplyList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.pageB,
						'limit': this.limitB,
						'activityId': this.activityId,
						'activityName': '',
						'userName': '',
						'phone': '',
						'status': '',
					})
				}).then(({
					data
				}) => {
					console.log('', data)
					if (data.code == 0) {
						this.tableDataLoading = false
						if (data.data.list.length > 0) {
							for (var i in data.data.list) {
								let payMoney = ''
								let zhiMoney = ''
								let feiMoney = ''
								if (data.data.list[i].payMoney) {
									payMoney = Number(data.data.list[i].payMoney)
								} else {
									payMoney = 0
								}
								if (data.data.list[i].zhiMoney) {
									zhiMoney = Number(data.data.list[i].zhiMoney)
								} else {
									zhiMoney = 0
								}
								if (data.data.list[i].feiMoney) {
									feiMoney = Number(data.data.list[i].feiMoney)
								} else {
									feiMoney = 0
								}
								data.data.list[i].pingMoney = (payMoney - zhiMoney - feiMoney).toFixed(2)
							}
						}
						let returnData = data.data
						this.baomingData = returnData
					} else {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: data.msg,
							type: 'warning'
						});
					}
				})
			},
			// 签到列表弹框
			qiandao(row) {
				this.activityId = row.activityId
				this.pageB = 1
				this.dialogFormVisibleQd = true
				this.qiandaoSelect()
			},
			// 获取签到列表
			qiandaoSelect() {
				this.$http({
					url: this.$http.adornUrl(`message/selectActivitySignList`),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.pageB,
						'limit': this.limitB,
						'state': 110,
						'platform': '',
						'activityId': this.activityId
					})
				}).then(({
					data
				}) => {
					console.log('', data)
					if (data.code == 0) {
						this.tableDataLoading = false
						let returnData = data.data
						this.baomingData = returnData
					} else {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: data.msg,
							type: 'warning'
						});
					}
				})
			},
			// 活动相册弹框
			xiangce(row) {
				this.activityId = row.activityId
				this.pageB = 1
				this.dialogFormVisibleXc = true
				this.xiangceSelect()
			},
			xiangceSelect() {
				this.tableDataLoadingB = true
				this.$http({
					url: this.$http.adornUrl('activityPhoto/selectActivityPhotoList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.pageB,
						'limit': this.limitB,
						'userName': '',
						'activityName': '',
						'phone': '',
						'activityId': this.activityId
					})
				}).then(({
					data
				}) => {
					console.log('', data)
					this.tableDataLoadingB = false
					if (data.code == 0) {
						let returnData = data.data
						this.baomingData = returnData
					} else {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: data.msg,
							type: 'warning'
						});
					}
				})
			},
			// 最强详情
			zuiqiang(row) {
				this.activityId = row.activityId
				this.pageB = 1
				this.dialogFormVisibleZq = true
				this.zuiqiangSelect()
			},
			zuiqiangSelect() {
				this.tableDataLoadingB = true
				this.$http({
					url: this.$http.adornUrl('activity/selectMaxCatAndMouseList'),
					method: 'get',
					params: this.$http.adornParams({
						'activityId': this.activityId
					})
				}).then(({
					data
				}) => {
					console.log('', data)
					this.tableDataLoadingB = false
					if (data.code == 0) {
						let returnData = data.data
						this.baomingData = returnData
					} else {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: data.msg,
							type: 'warning'
						});
					}
				})
			},
			// 活动聊天内容
			complainDetailsH(row) {
				this.pageB = 1
				this.activityId = row.activityId
				this.neirongSelect(this.activityId)
				this.dialogFormVisible = true
			},
			select1() {
				this.pageB = 1
				this.neirongSelect(this.activityId)
			},
			// 重置
			cleans1() {
				this.content = ''
				this.pageB = 1
				this.neirongSelect(this.activityId)
			},
			// 获取活动聊天内容列表
			neirongSelect(activityId) {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('activityChat/selectChatContent'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.pageB,
						'limit': this.limitB,
						'activityId': this.activityId,
						'content': this.content
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.userData = returnData
				})
			},
			// 获取简介标签
			xianshi() {
				this.$http({
					url: this.$http.adornUrl('app/common/type/854'),
					method: 'get',
					data: this.$http.adornData({})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						if (data.data.value) {
							this.jjList = data.data.value.split(',')
						} else {
							this.jjList = []
						}
					}
				})
			},
			// 获取省市区
			handleChange55(value) {
				value = this.$refs['cascaderAddr55'].currentLabels
				this.province = value[0]
				this.city = value[1]
				this.district = value[2]
				if (this.city == '市辖区') {
					this.city = this.province
				}
				console.log(this.$refs['cascaderAddr55'].currentLabels)
			},
			handleChangeD55(value) {
				console.log(value)
				console.log(value, this.$refs['cascaderAddrDl'].currentLabels)
				value = this.$refs['cascaderAddrDl'].currentLabels
				this.province = value[0]
				this.city = value[1]
				this.district = value[2]
				if (this.city == '市辖区') {
					this.city = this.province
				}
				console.log(value, this.$refs['cascaderAddrDl'].currentLabels)
			},
			// 清空地区
			qingkong() {
				this.storeAddre = '请选择省市区'
				this.province = '' //省
				this.city = ''
				this.district = '' //区
				this.storeAddress = []
			},

			// 订单分析选择日期
			animeOrder() {
				console.log('info', this.info)
				this.taskData()
				// this.colonel()
			},
			// 订单分析年月日
			orderfenxi(value) {
				this.page = 1
				let vanumber = value
				this.flag = value
				this.taskData()

			},
			// 代理统计
			taskData() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('admin/dataCenter/getAgentAuthCount'),
					method: 'get',
					params: this.$http.adornParams({
						'userId': userId
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.shulaingData = returnData
				})
				this.$http({
					url: this.$http.adornUrl('admin/dataCenter/getAgentActivityCount'),
					method: 'get',
					params: this.$http.adornParams({
						'userId': userId
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.shuliangData = returnData
				})
				this.$http({
					url: this.$http.adornUrl('admin/dataCenter/getAgentAuthCount'),
					method: 'get',
					params: this.$http.adornParams({
						'userId': userId
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.dailiData = returnData
				})
			},
			// 修改信用分弹框
			creditScoreChange(row) {
				this.type = ''
				this.money = ''
				this.content = ''
				this.dialogFormVisibleXyf = true
			},
			StairNoticeToXyf() {
				let userId = this.$route.query.userId
				if (this.type == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请选择修改类型',
						type: 'warning'
					})
					return
				}

				var jia = this.tablenum.creditScore + Number(this.money)
				var jian = this.tablenum.creditScore - Number(this.money)
				if (this.money == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入分数',
						type: 'warning'
					});
					return
				}
				console.log(jia)
				if (this.type == 1) {
					if (jia > 10) {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '信用分最高为10',
							type: 'warning'
						});
						return
					}
				}
				if (this.type == 2) {
					if (jian < 0) {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '信用分最低为0',
							type: 'warning'
						});
						return
					}
				}
				if (this.content == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入理由',
						type: 'warning'
					})
					return
				}
				if (this.content.length > 100) {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '修改原因字数不能超过100字',
						type: 'warning'
					});
					return
				}
				this.$http({
					url: this.$http.adornUrl('admin/creditRecord/updateUserCredit'),
					method: 'post',
					params: this.$http.adornParams({
						'userId': userId,
						'type': this.type,
						'score': this.money,
						'remark': this.content
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.$message({
							message: '修改成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dataSelect()
							}
						})
						this.dialogFormVisibleXyf = false
					} else {
						this.$message.error(data.msg)
					}

				})
			},
			// 信用分明细数据
			xinyongSelect() {
				let userId = this.$route.query.userId
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('admin/creditRecord/getCreditRecordList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'riderUserName': '',
						'riderUserId': userId,
						'userId': userId,
						'riderPhone': ''
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.tableDataLoading = false
						let returnData = data.data
						this.tableDataXyf = returnData
					} else {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: data.msg,
							type: 'warning'
						});
					}
				})
			},
			// 次数明细数据
			cishuSelect() {
				let userId = this.$route.query.userId
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('admin/createCountRecord/getCreateCountRecordList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'riderUserName': '',
						'type': '',
						'userId': userId,
						'recordId': '',
						'classify': '',
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.tableDataLoading = false
						let returnData = data.data
						this.tableDataCs = returnData
					} else {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: data.msg,
							type: 'warning'
						});
					}
				})
			},
			// 门票明细数据
			menpiaoSelect() {
				let userId = this.$route.query.userId
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('usertickets/detailsList'),
					method: 'post',
					data: this.$http.adornData({
						'pageNum': this.page,
						'pageSize': this.limit,
						'userId': userId,
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.tableDataLoading = false
						let returnData = data.data
						this.tableDataMp = returnData
					} else {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: data.msg,
							type: 'warning'
						});
					}
				})
			},
			// 修改密码
			ageChangeMm(row) {
				// if(row.emailName){
				// 	this.emailU = row.emailName
				// }else{
				// 	this.emailU = ''
				// }
				this.age = ''
				this.dialogFormVisibleMm = true
			},
			mmNoticeTo() {
				console.log('this.age', this.age.length)
				var patrn = /^(\w){6,20}$/;
				if (this.age == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入密码',
						type: 'warning'
					})
					return
				}
				if (!patrn.exec(this.age)) {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入6-20位的密码',
						type: 'warning'
					})
					return
				}
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('user/updatePwd'),
					method: 'post',
					data: this.$http.adornData({
						// params: this.$http.adornParams({
						'userId': userId,
						'pwd': this.age,
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.$message({
							message: '修改成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dialogFormVisibleMm = false
								this.dataSelect()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {}
						})
					}
				})
			},
			// 团购订单
			tgSelect() {
				let userId = this.$route.query.userId
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('groupOrders/findMyList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page - 1,
						'size': this.limit,
						'status': this.status,
						'userId': userId
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.tuangouData = returnData
				})
			},
			// 用户地址
			dizhiSelect() {
				let userId = this.$route.query.userId
				this.page = this.page - 1
				this.$http({
					url: this.$http.adornUrl('address/findByUserId'),
					method: 'get',
					params: this.$http.adornParams({
						'userId': userId
					})
				}).then(({
					data
				}) => {
					console.log('地址,', data)
					this.tableDataLoading = false
					let returnData = data.data;
					this.dizhiData = returnData;
				})
			},
			// 添加地址
			adddates(row) {

				this.userId = this.$route.query.userId
				if (row != 0) {
					this.missions = row
					this.titles = '修改地址'
					this.consignee = row.consignee
					this.mobile = row.mobile
					this.provinces = row.provinces
					this.detail = row.detail
					this.ids = row.id
					this.createAt = row.createAt

					this.isDefault = Number(row.isDefault)
					this.province = row.province
					this.storeAddre = row.provinces
				} else {
					this.titles = '添加地址'
					this.storeAddre = '请选择城市'
					this.consignee = ''
					this.mobile = ''
					this.provinces = ''
					this.detail = ''
					this.isDefault = 0
				}
				console.log(this.userId)
				this.dialogFormVisibleDz = true
			},
			// 删除地址
			deleteStair(row) {
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl(`address/delete/?id=${row.id}`),
						method: 'get',
						params: this.$http.adornData({})
					}).then(({
						data
					}) => {
						if (data.status == 0) {
							this.$message({
								message: '删除成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dizhiSelect()
								}
							})
						} else {
							this.$message({
								message: data.msg,
								type: 'warning',
								duration: 1500,
								onClose: () => {}
							})
						}

					})
				})
			},
			// 确定添加
			addmissionNoticeTo() {
				if (this.consignee == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入收货人',
						type: 'warning'
					});
					return
				}
				if (this.mobile == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入电话',
						type: 'warning'
					});
					return
				}
				if (this.provinces == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请选择城市',
						type: 'warning'
					});
					return
				}
				if (this.detail == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入详细地址',
						type: 'warning'
					});
					return
				}
				if (this.isDefault == 0) {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请选择地址是否默认',
						type: 'warning'
					});
					return
				}
				let urls = ''
				if (this.titles == '添加地址') {
					urls = 'address/save'
				} else {
					urls = 'address/update'
				}
				let that = this
				that.$http({
					url: that.$http.adornUrl(urls),
					method: 'post',
					data: that.$http.adornData({
						'consignee': that.consignee,
						'mobile': that.mobile,
						'provinces': that.provinces,
						'detail': that.detail,
						'isDefault': that.isDefault,
						'userId': that.userId,
						'id': that.ids,
						'createAt': that.createAt
					})
				}).then(({
					data
				}) => {
					console.log('提交结果', data)
					if (data.status == 0) {
						that.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								that.dialogFormVisibleDz = false
								that.dizhiSelect()
							}
						})
					} else {
						that.$message({
							message: data.msg,
							duration: 1800,
							type: 'warning'
						});
					}

				})
			},
			handleChangeDz(value) {
				value = this.$refs['cascaderAddrDz'].currentLabels
				this.province = value[0]

				this.city = value[1]
				this.district = value[2]
				this.provinces = value[0] + value[1] + value[2]
				this.form.city = value[1]
				if (this.city == '市辖区') {
					this.city = this.province
				}
				if (this.form.city == '市辖区') {
					this.city = this.province
				}
				console.log(this.$refs['cascaderAddrDz'].currentLabels)
			},
			// 默认地址
			changeDz(addressId) {
				this.$http({
					url: this.$http.adornUrl(`wm/updateGoodsStatusById?goodsId=${addressId}`),
					method: 'post',
					data: this.$http.adornData({})
				}).then(({
					data
				}) => {
					if (data.status == 0) {
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dizhiSelect()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							duration: 1800,
							type: 'warning',
							onClose: () => {
								this.dizhiSelect()
							}
						})
					}

				})
			},
			// 我的申请
			shenqingSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('/userApply/selectUserApplyList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'userId': userId
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.shenqingdanData = returnData
				})
			},
			// 资料列表
			heimingdanSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('/userIssue/selectUserIssueList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'userId': userId
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.heimingdanData = returnData
				})
			},
			// 拉出黑名单
			selectHmd(byUserId) {
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('blacklist/insertBlacklist'),
					method: 'post',
					params: this.$http.adornParams({
						'userId': userId,
						'byUserId': byUserId
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.$message({
							message: '修改成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dialogFormVisible8 = false
								this.heimingdanSelect()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {}
						})
					}

				})
			},
			// 我的打赏
			dashangSelect1() {
				this.tableDataLoading1 = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('gift/selectGiftUser'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'userId': userId,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading1 = false
					let returnData = data.data;
					this.dashangData = returnData;
				})
			},
			// 我的礼物
			liwuSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('gift/selectGiftUser'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'sendUserId': userId
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.liwuData = returnData;
				})
			},
			// 修改青少年模式密码
			changeQsnMm(row, index) {
				this.contents = ''
				if (index == 1) {
					let userId = this.$route.query.userId
					this.titles = '关闭青少年模式'
					this.$confirm(`确定关闭青少年模式?`, '提示', {
						confirmButtonText: '确定',
						cancelButtonText: '取消',
						type: 'warning'
					}).then(() => {
						this.$http({
							url: this.$http.adornUrl('user/closeBaby'),
							method: 'post',
							params: this.$http.adornParams({
								'userId': userId,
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
										this.dataSelect()
									}
								})
							} else {
								this.$message({
									message: data.msg,
									type: 'warning',
									duration: 1500,
									onClose: () => {}
								})
							}

						})
					})
				}
				if (index == 2) {
					this.titles = '开启青少年模式'
					this.dialogFormVisibleQsn = true
				}
				if (index == 3) {
					this.titles = '修改青少年模式密码'
					this.dialogFormVisibleQsn = true
				}


			},
			// 确认修改青少年模式密码
			mmGuanjianci() {
				let userId = this.$route.query.userId
				if (this.contents == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入密码',
						type: 'warning'
					});
					return
				}

				if (this.titles == '修改青少年模式密码') {
					if (this.contents >= 10000) {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '请输入四位有效数字',
							type: 'warning'
						});
						return
					}
					var url = 'user/updateBabyPwd'
				}
				if (this.titles == '开启青少年模式') {
					var url = 'user/setBabyPwd'
				}
				this.$http({
					url: this.$http.adornUrl(url),
					method: 'post',
					params: this.$http.adornParams({
						'userId': userId,
						'babyPwd': this.contents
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
								this.dataSelect()
								this.dialogFormVisibleQsn = false
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {}
						})
					}

				})
			},
			// 获取点赞、粉丝、关注数据
			dataSelectNum() {
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl(`gambit/queryUserCount/${userId}`),
					method: 'get',
					params: this.$http.adornParams({
						// 'userId': userId
					})
				}).then(({
					data
				}) => {
					if (data.status === 0) {
						let returnData = data.data
						this.tablenumNum = returnData

					}
				})
			},
			// 修改金币 弹框
			rechargenoneJb() {
				this.dialogFormVisibleJb = true
			},
			StairNoticeToJb() {
				let userId = this.$route.query.userId
				if (this.type == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请选择修改类型',
						type: 'warning'
					})
					return
				}
				if (this.money == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入金额',
						type: 'warning'
					})
					return
				}
				this.$http({
					url: this.$http.adornUrl('userCoinBalance/editUserCoin'),
					method: 'post',
					data: this.$http.adornData({
						'userId': userId,
						'userCoin': this.money,
						'type': this.type,
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.$message({
							message: '修改成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.type = ''
								this.money = ''
								this.dataSelect()
							}
						})
						this.dialogFormVisibleJb = false
					} else {
						this.$message.error(data.msg)
					}
				})
			},
			// 获取钱包明细
			walletSelectJb() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('coinType/coinRecord'),
					method: 'post',
					data: this.$http.adornData({
						'pageNum': this.page,
						'pageSize': this.limit,
						'userId': userId
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.walletDataJb = returnData
				})
			},
			// 我创建的群
			chuangjianqunSelect() {
				this.tableDataLoading1 = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('groupInfo/myCreate'),
					method: 'post',
					data: this.$http.adornData({
						'pageNum': this.page,
						'pageSize': this.limit,
						'userId': userId,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading1 = false
					let returnData = data.data;
					this.chuangjainqunData = returnData;
				})
			},

			// 我加入的群
			jiaruqunSelect() {
				this.tableDataLoading1 = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('groupUserInfo/myJoin'),
					method: 'post',
					data: this.$http.adornData({
						'pageNum': this.page,
						'pageSize': this.limit,
						'userId': userId,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading1 = false
					let returnData = data.data;
					this.chuangjainqunData = returnData;
				})
			},
			// 解锁记录
			jiesuoSelect() {
				this.tableDataLoading1 = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('groupUserInfo/unLockListByUid'),
					method: 'post',
					data: this.$http.adornData({
						'pageNum': this.page,
						'pageSize': this.limit,
						'userId': userId,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading1 = false
					let returnData = data.data;
					this.tableDataJs = returnData;
				})
			},
			// 模版配置 弹框
			mobanBtn(row) {
				this.typeId = row.id
				this.pageMb = 1
				this.dataSelectMb()
				this.dialogFormVisibleMb = true
			},
			shauxinMb() {
				this.pageMb = 1
				this.dataSelectMb()
			},
			clearMb() {
				this.pageMb = 1
				this.nickNameT = ''
				this.sexT1 = ''
				this.phoneT = ''
				this.dataSelectMb()
			},
			// 获取数据列表
			dataSelectMb() {
				this.tableDataLoadingMb = true
				this.$http({
					url: this.$http.adornUrl('groupUserInfo/queryUnlockInfo'),
					method: 'post',
					data: this.$http.adornData({
						// params: this.$http.adornParams({
						'pageNum': this.pageMb,
						'pageSize': this.limitMb,
						'groupId': this.typeId,
						'nickName': this.nickNameT,
						'sex': this.sexT1,
						'phone': this.phoneT,
					})
				}).then(({
					data
				}) => {
					if (data && data.code === 0) {
						this.tableDataLoadingMb = false
						let returnData = data.data;
						this.tableDataQyh = returnData;
					}

				})
			},

			handleCurrentChangeMb(val) {
				this.pageMb = val
				this.dataSelectMb()
			},
			handleSizeChangeMb(val) {
				this.limitMb = val
				this.dataSelectMb()
			},
			// 修改
			amendBannerMb() {
				this.userBtn(2)
				this.dialogFormVisiblemb2 = true
			},
			//删除模版
			deletesMb(row) {
				let delid = row.id
				this.$confirm(`确定移除用户?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl(`groupUserInfo/del//${delid}`),
						method: 'get',
						params: this.$http.adornParams({})
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.$message({
								message: '操作成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dataSelectMb()
								}
							})
						} else {
							this.$message({
								message: data.msg,
								type: 'warning',
								duration: 1500,
								onClose: () => {}
							})
						}

					})
				}).catch(() => {})
			},

			// 获取用户弹框
			userBtn(index) {
				this.types = index
				this.userName = ''
				this.sexT = ''
				this.cityT = ''
				this.provinceT = ''
				this.storeAddres = '请选择城市'
				this.storeAddressT = []
				this.pageU = 1
				this.dataSelectUser()
				this.dialogFormVisiblePt = true
			},
			selectUser() {
				this.pageU = 1
				this.dataSelectUser()
			},
			clearUser() {
				this.sexT = ''
				this.cityT = ''
				this.provinceT = ''
				this.storeAddres = '请选择城市'
				this.storeAddressT = []
				this.pageU = 1
				this.dataSelectUser()
			},
			// 获取平台用户
			dataSelectUser() {
				this.tableDataLoadingPt = true
				this.$http({
					url: this.$http.adornUrl('user/selectUserList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.pageU,
						'limit': this.limitU,
						'isVip': '',
						'member': -1,
						'userName': this.userName,
						'inviterCode': '',
						'startTime': '',
						'endTime': '',
						'isAuthentication': -1,
						'phone': '',
						'sex': this.sexT,
						'isAgent': '',
						'sysUser': '',
						'city': this.cityT,
						'province': this.provinceT,
					})
				}).then(({
					data
				}) => {
					let returnData = data.data
					this.tableDataUder = returnData
					this.tableDataLoadingPt = false
				})
			},
			// 选择用户
			xuanze(row) {
				this.userName = row.userName
				this.userId = row.userId
				this.dialogFormVisiblePt = false
			},
			// 获取省市区
			handleChange5(value) {
				value = this.$refs['cascaderAddr1'].currentLabels
				this.provinceT = value[0]
				this.cityT = value[1]
				// this.district = value[2]
				if (this.cityT == '市辖区') {
					this.cityT = ''
				}
				this.pageU = 1
				this.selectUser()
			},
			// 选择用户 加入群
			xuanzeJr(row) {
				this.$http({
					url: this.$http.adornUrl('groupUserInfo/save'),
					method: 'post',
					data: this.$http.adornData({
						'userId': row.userId,
						'groupId': this.typeId,
						'remark': '',
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.dialogFormVisiblePt = false
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dataSelectMb()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {}
						})
					}

				})
			},
			handleSizeChangeU(val) {
				this.limitU = val;
				this.dataSelectUser()
			},
			handleCurrentChangeU(val) {
				this.pageU = val;
				this.dataSelectUser()
			},
			// 操作日志
			dataSelectCzrz() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl('sys/log/operation/page'),
					method: 'post',
					data: this.$http.adornData({
						'pageNum': this.page,
						'pageSize': this.limit,
						'order': '',
						'orderField': '',
						'userName': '',
						'creatorName': '',
						'status': '',
						'userType': '',
						'userId': userId,
						'_t': '',
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.tableData = returnData
				})
			},
			// 我的圈子
			dataSelectQz() {
				let userId = this.$route.query.userId
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('admin/groupPlan/groupPlanList'),
					method: 'post',
					data: this.$http.adornData({
						'pageNum': this.page,
						'pageSize': this.limit,
						'adminUserName': '',
						'circleName': '',
						'circleStatus': '',
						'circleType': '',
						'startTime': '',
						'endTime': '',
						'userId': userId
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.tableDataQz = returnData
				})
			},
			// 第三方订单
			dataSelectDsf() {
				let userId = this.$route.query.userId
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('jtk/selectJktOrdersList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'phone': '',
						'userName': '',
						'brandId': '',
						'orderTitle': '',
						'orderSn': '',
						'status': '',
						'startTime': '',
						'endTime': '',
						'userId': userId
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.tableDataDsf = returnData
				})
			},
			ageChange(age, index) {
				this.indexType = index
				this.age = age
				this.dialogFormVisibleUser = true
			},
			// 修改
			StairNoticeToUp() {
				let userId = this.$route.query.userId
				let datas = {}
				datas.userId = userId
				datas.email = this.age
				this.$http({
					url: this.$http.adornUrl('user/updateUserByUserId'),
					method: 'post',
					data: this.$http.adornData(datas)
				}).then(({
					data
				}) => {
					console.log('data', data)
					if (data.code == 0) {
						this.$message({
							message: '修改成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dialogFormVisibleUser = false
								this.dataSelect()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {}
						})
					}
			
				})
			},

		},
		mounted() {
			this.dataSelect()
			this.dataSelectNum()
		},
	}
</script>

<style scoped="scoped">
	.detailtabel h2 {
		margin-top: 0;
	}

	.detailtabel .table_main table {
		width: 100%;
	}

	.detailtabel .table_main {
		border: 1px solid #e8e8e8;
	}

	.detailtabel table tr {
		border-bottom: 1px solid #e8e8e8;
	}

	.detailtabel table tr th {
		background-color: #fafafa;
		padding: 16px 24px;
		border-right: 1px solid #e8e8e8;
		border-bottom: 1px solid #e8e8e8;
	}

	.detailtabel table tr td {
		padding: 16px 24px;
		border-right: 1px solid #e8e8e8;
		border-bottom: 1px solid #e8e8e8;
	}

	.detailtabel table th {
		color: rgba(0, 0, 0, .85);
		font-weight: 400;
		font-size: 14px;
		line-height: 1.5;
	}

	.border-rt {
		border-right: none !important;
	}

	.border-bt {
		border-bottom: none !important;
	}

	.imgs {
		position: relative;
		border-radius: 6px;
		width: 148px;
		height: 148px;
		margin: 5px;
		display: inline-block;
	}

	.dels {
		position: absolute;
		top: 0;
		left: 0;
		display: none;
	}

	.dels .el-icon-delete {
		line-height: 148px;
		padding-left: 58px;
		font-size: 25px;
		color: #fff;
	}

	.imgs:hover .dels {
		width: 100%;
		height: 100%;
		background: #000;
		display: block;
		opacity: 0.5;
	}

	.detailtabel h2 {
		margin-top: 0;
	}

	.detailtabel .table_main table {
		width: 100%;
	}

	.detailtabel .table_main {
		border: 1px solid #e8e8e8;
	}

	.detailtabel table tr {
		border-bottom: 1px solid #e8e8e8;
	}

	.detailtabel table tr th {
		background-color: #fafafa;
		padding: 16px 24px;
		border-right: 1px solid #e8e8e8;
		border-bottom: 1px solid #e8e8e8;
	}

	.detailtabel table tr td {
		padding: 16px 24px;
		border-right: 1px solid #e8e8e8;
		border-bottom: 1px solid #e8e8e8;
	}

	.detailtabel table th {
		color: rgba(0, 0, 0, .85);
		font-weight: 400;
		font-size: 14px;
		line-height: 1.5;
	}

	.border-rt {
		border-right: none !important;
	}

	.border-bt {
		border-bottom: none !important;
	}

	.box {
		padding: 44px;
		border: 1px solid #eee;
		margin: 15px 10px;
	}

	.box_num {
		font-size: 14px;
		color: #66b1ff;
	}

	.box_num .box_color {
		color: #333;
		font-size: 14px;
		margin-bottom: 15px;
	}

	.box_num div span {
		font-size: 20px;
		margin-left: 5px;
	}

	.text_color {
		color: #4f9dec;
	}

	.text_color span {
		margin-right: 5px;
	}

	.titlesTop {
		color: #999;
		font-size: 18px;
		font-weight: 600;
		margin: 5px 10px;
	}

	.html1 p img {
		width: 50px;
		height: auto;
	}
	/* ===== nf refactor: profile & kpi ===== */
	.nf-page-hero__back { display: inline-flex; align-items: center; gap: 4px; font-size: 14px; color: var(--nf-brand, #ff56b6); text-decoration: none; margin-bottom: 10px; }
	.nf-page-hero__back-icon { width: 1.2em; height: 1.2em; }
	.nf-tabs-bar { margin-bottom: 0; }
	.nf-tabs-bar >>> .el-tabs__header { margin-bottom: 0; background: var(--nf-card-bg, #fff); border: 1px solid var(--nf-border, #E8EAED); border-bottom: none; border-radius: 8px 8px 0 0; padding: 0 16px; box-shadow: var(--nf-shadow-card, 0 1px 4px rgba(0,0,0,0.06)); }
	.nf-tabs-bar >>> .el-tabs__content { overflow: visible; }
	.nf-tabs-bar .nf-table-card { margin-bottom: 0; border-radius: 0 0 8px 8px; margin-top: 0; border-top: none; }
	.nf-kpi-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12px; margin-bottom: 16px; }
	.nf-kpi-card { background: var(--nf-sidebar-bg-alt, #F7F8FA); border: 1px solid var(--nf-border, #E8EAED); border-radius: 8px; padding: 16px; }
	.nf-kpi-card__label { font-size: 13px; color: var(--nf-text-secondary, #909399); margin-bottom: 8px; line-height: 1.4; }
	.nf-kpi-card__value { font-size: 22px; font-weight: 600; color: var(--nf-brand, #ff56b6); line-height: 1.3; }
	.nf-kpi-card__value--money { color: #f56c6c; display: flex; align-items: center; flex-wrap: wrap; gap: 8px; }
	.nf-kpi-card__unit { font-size: 13px; font-weight: 400; color: var(--nf-text-secondary, #909399); margin-left: 4px; }
	.nf-inline-action { color: var(--nf-brand, #ff56b6) !important; background: transparent !important; border: none !important; padding: 0 !important; font-size: 12px !important; font-weight: 400 !important; }

	/* profile layout */
	.nf-profile { display: flex; flex-direction: column; gap: 16px; }
	.nf-profile__head { display: flex; align-items: center; gap: 20px; padding: 16px; background: linear-gradient(135deg, var(--nf-brand-lite, #ffebf6), var(--nf-sidebar-bg-alt, #F7F8FA)); border: 1px solid var(--nf-border, #E8EAED); border-radius: 10px; flex-wrap: wrap; }
	.nf-profile__avatar { display: flex; flex-direction: column; align-items: center; gap: 6px; flex-shrink: 0; }
	.nf-profile__avatar img { width: 72px; height: 72px; border-radius: 50%; object-fit: cover; border: 2px solid #fff; box-shadow: 0 2px 8px rgba(0,0,0,0.08); }
	.nf-profile__main { flex: 1; min-width: 200px; }
	.nf-profile__name-row { display: flex; align-items: center; gap: 10px; margin-bottom: 10px; flex-wrap: wrap; }
	.nf-profile__name { font-size: 18px; font-weight: 700; color: var(--nf-text-primary, #1a2433); }
	.nf-profile__status { display: inline-flex; align-items: center; gap: 6px; padding: 3px 10px; border-radius: 100px; font-size: 12px; font-weight: 600; color: #10b981; background: rgba(16,185,129,0.1); }
	.nf-profile__status.is-disabled { color: #f56c6c; background: rgba(245,108,108,0.1); }
	.nf-profile__status-dot { width: 7px; height: 7px; border-radius: 50%; background: currentColor; }
	.nf-profile__meta { display: flex; flex-wrap: wrap; gap: 18px; }
	.nf-profile__meta span { display: inline-flex; align-items: baseline; gap: 6px; font-size: 13px; color: var(--nf-text-secondary, #909399); }
	.nf-profile__meta em { font-style: normal; color: var(--nf-text-secondary, #909399); }
	.nf-profile__meta b { font-weight: 600; color: var(--nf-text-regular, #303133); }
	.nf-profile__actions { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; }

	.nf-profile__section { border: 1px solid var(--nf-border, #E8EAED); border-radius: 10px; overflow: hidden; }
	.nf-profile__section-head { display: flex; align-items: center; gap: 8px; padding: 12px 16px; background: var(--nf-sidebar-bg-alt, #F7F8FA); font-size: 14px; font-weight: 600; color: var(--nf-text-primary, #1a2433); border-bottom: 1px solid var(--nf-border, #E8EAED); }
	.nf-profile__section-head i { color: var(--nf-brand, #ff56b6); }

	.nf-desc-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 1px; background: var(--nf-border, #E8EAED); }
	.nf-desc-item { display: flex; align-items: flex-start; gap: 12px; padding: 14px 16px; background: var(--nf-card-bg, #fff); min-width: 0; }
	.nf-desc-item--full { grid-column: 1 / -1; }
	.nf-desc-item__label { flex-shrink: 0; width: 96px; font-size: 13px; color: var(--nf-text-secondary, #909399); line-height: 1.6; }
	.nf-desc-item__value { flex: 1; font-size: 14px; color: var(--nf-text-regular, #303133); line-height: 1.6; word-break: break-all; display: flex; align-items: center; flex-wrap: wrap; gap: 8px; }
	.nf-desc-item__value .el-button + .el-button { margin-left: 0 !important; }

	.nf-thumb-list { display: flex; flex-wrap: wrap; gap: 8px; }
	.nf-thumb { display: inline-block; }
	.nf-thumb__img { width: 56px; height: 56px; border-radius: 6px; object-fit: cover; border: 1px solid var(--nf-border, #E8EAED); cursor: pointer; }
	.nf-empty { color: var(--nf-text-secondary, #909399); font-size: 13px; }

	.nf-tag { display: inline-block; padding: 2px 10px; border-radius: 100px; font-size: 12px; font-weight: 600; }
	.nf-tag--success { color: #10b981; background: rgba(16,185,129,0.1); }
	.nf-tag--info { color: var(--nf-text-secondary, #909399); background: var(--nf-sidebar-bg-alt, #F7F8FA); }
</style>
