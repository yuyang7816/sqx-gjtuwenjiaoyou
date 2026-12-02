<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">用户管理</span>
			<h2 class="nf-page-hero__title">用户列表</h2>
			<p class="nf-page-hero__desc">管理平台注册用户，支持按昵称、手机号、邮箱、邀请码等条件筛选，查看用户资料与佣金配置</p>
		</div>

		<div class="nf-filter-card" v-if="activeName === 'first'">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
				<el-form-item label="用户昵称">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入用户昵称"
						v-model="userName"></el-input>
				</el-form-item>
				<el-form-item label="手机号">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入手机号"
						v-model="phone"></el-input>
				</el-form-item>
				<el-form-item label="邮箱">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入邮箱"
						v-model="emailName"></el-input>
				</el-form-item>
				<el-form-item label="邀请人邀请码">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入邀请人邀请码"
						v-model="inviterCode"></el-input>
				</el-form-item>
				<el-form-item label="性别">
					<el-select v-model="sexT" class="nf-filter-input" @change="select()">
						<el-option v-for="item in sexList" :key="item.value" :label="item.title" :value="item.id">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="渠道来源">
					<el-select v-model="platform" class="nf-filter-input" @change="select()">
						<el-option v-for="item in platforms" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="开始时间">
					<el-date-picker class="nf-filter-input nf-filter-input--wide" v-model="startTime" align="right"
						type="datetime" default-time="00:00:00" placeholder="选择开始时间">
					</el-date-picker>
				</el-form-item>
				<el-form-item label="截止时间">
					<el-date-picker class="nf-filter-input nf-filter-input--wide" v-model="endTime" align="right"
						type="datetime" default-time="23:59:59" placeholder="选择截止时间">
					</el-date-picker>
				</el-form-item>
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-search" @click="select">查询</el-button>
					<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans">重置</el-button>
				</el-form-item>
			</el-form>
		</div>

		<div class="nf-filter-card" v-if="activeName === 'four'">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
				<el-form-item label="用户昵称">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入用户昵称"
						v-model="userName"></el-input>
				</el-form-item>
				<el-form-item label="手机号">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入手机号"
						v-model="phone"></el-input>
				</el-form-item>
				<el-form-item label="邮箱">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入邮箱"
						v-model="emailName"></el-input>
				</el-form-item>
				<el-form-item label="性别">
					<el-select v-model="sexT" class="nf-filter-input" @change="select()">
						<el-option v-for="item in sexList" :key="item.value" :label="item.title" :value="item.id">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="开始时间">
					<el-date-picker class="nf-filter-input nf-filter-input--wide" v-model="startTime" align="right"
						type="datetime" default-time="00:00:00" placeholder="选择开始时间">
					</el-date-picker>
				</el-form-item>
				<el-form-item label="截止时间">
					<el-date-picker class="nf-filter-input nf-filter-input--wide" v-model="endTime" align="right"
						type="datetime" default-time="23:59:59" placeholder="选择截止时间">
					</el-date-picker>
				</el-form-item>
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-search" @click="select">查询</el-button>
					<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans">重置</el-button>
				</el-form-item>
			</el-form>
		</div>

		<el-tabs v-model="activeName" @tab-click="handleClick" class="nf-tabs-bar">
			<el-tab-pane label="全部用户" name="first">
				<div class="nf-table-card">
				<el-table v-loading="tableDataLoading" :data="tableData.list" @selection-change="changeFun"
					height="600px">
					<el-table-column type="selection">
					</el-table-column>
					<el-table-column fixed prop="userId" label="编号"></el-table-column>
					<el-table-column fixed prop="userName" label="昵称" width="150">
						<template slot-scope="scope">
							<span style="color: #f56c6c;">{{ scope.row.userName ? scope.row.userName : '未绑定' }}</span>
						</template>
					</el-table-column>
					<el-table-column fixed prop="email" label="邮箱" width="150">
						<template slot-scope="scope">
							<span style="color: #f56c6c;">{{scope.row.email ? scope.row.email : '-'}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="sex" label="性别">
						<template slot-scope="scope">
							<span v-if="scope.row.sex==1">男</span>
							<span v-else-if="scope.row.sex==2">女</span>
							<span v-else>未设置</span>
						</template>
					</el-table-column>
					<el-table-column label="图像">
						<template slot-scope="scope">
							<img v-if="scope.row.avatar==null" src="~@/assets/img/avatar.png" alt="" width="40"
								height="40">
							<img v-else :src="scope.row.avatar" alt="" width="40" height="40">
						</template>
					</el-table-column>
					<el-table-column prop="phone" label="手机号">
						<template slot-scope="scope">
							<span style="color: #4f9dec;cursor: pointer;" @click="updates(scope.row)">
								{{ scope.row.phone ? scope.row.phone : '未绑定' }}
							</span>
						</template>
					</el-table-column>
					<el-table-column prop="money" label="当前余额" width="80"></el-table-column>
					<!-- <el-table-column prop="isAuthentication" label="是否实名">
						<template slot-scope="scope">
							<span v-if="scope.row.isAuthentication==1">已实名</span>
							<span v-else>未实名</span>
						</template>
					</el-table-column> -->
					<el-table-column prop="platform" label="渠道来源">
						<template slot-scope="scope">
							<span>{{ scope.row.platform ? scope.row.platform : '-' }}</span>
						</template>
					</el-table-column>
					<el-table-column prop="rate" label="佣金比例" width="150">
						<template slot-scope="scope">
							<span>{{scope.row.rate?scope.row.rate:'0'}}</span>
							<el-button size="mini" :disabled="!isAuth('userList:updatebl')"
								style="color: #4f9dec;background: #fff;border: none;"
								@click="xiugai(scope.row,'rate')">修改</el-button>
							</span>
						</template>
					</el-table-column>
					<el-table-column prop="zhiRate" label="一级佣金比例" width="150">
						<template slot-scope="scope">
							<span>{{scope.row.zhiRate?scope.row.zhiRate:'0'}}</span>
							<el-button size="mini" :disabled="!isAuth('userList:updatebl')"
								style="color: #4f9dec;background: #fff;border: none;"
								@click="xiugai(scope.row,'zhiRate')">修改</el-button>
							</span>
						</template>
					</el-table-column>
					<el-table-column prop="feiRate" label="二级佣金比例" width="150">
						<template slot-scope="scope">
							<span>{{scope.row.feiRate?scope.row.feiRate:'0'}}</span>
							<el-button size="mini" :disabled="!isAuth('userList:updatebl')"
								style="color: #4f9dec;background: #fff;border: none;"
								@click="xiugai(scope.row,'feiRate')">修改</el-button>
							</span>
						</template>
					</el-table-column>
					<!-- <el-table-column prop="agentRate" label="代理佣金比例" width="150">
						<template slot-scope="scope">
							<span>{{scope.row.agentRate?scope.row.agentRate:'0'}}</span>
							<el-button size="mini" :disabled="!isAuth('userList:updatebl')"
								style="color: #4f9dec;background: #fff;border: none;"
								@click="xiugai(scope.row,'agentRate')">修改</el-button>
							</span>
						</template>
					</el-table-column> -->
					<el-table-column prop="consortiaGiftRate" label="礼物分成比例" width="150">
						<template slot-scope="scope">
							<span>{{scope.row.consortiaGiftRate?scope.row.consortiaGiftRate:'0'}}</span>
							<el-button size="mini" :disabled="!isAuth('userList:updatebl')"
								style="color: #4f9dec;background: #fff;border: none;"
								@click="xiugai(scope.row,'consortiaGiftRate')">修改</el-button>
							</span>
						</template>
					</el-table-column>

					<!-- <el-table-column prop="isVip" label="是否是会员">
						<template slot-scope="scope">
							<span v-if="scope.row.isVip==1">是</span>
							<span v-else>否</span>
						</template>
					</el-table-column> -->
					<!-- <el-table-column prop="consortiaId" label="是否是活动用户">
						<template slot-scope="scope">
							<span v-if="scope.row.consortiaId==1">是</span>
							<span v-else>否</span>
						</template>
					</el-table-column> -->
					<el-table-column prop="invitationCode" label="邀请码"></el-table-column>
					<el-table-column label="邀请人邀请码">
						<template slot-scope="scope">
							<span style="color: #4f9dec;cursor: pointer;"
								@click="updates2(scope.row)">{{ scope.row.inviterCode ? scope.row.inviterCode : '未绑定' }}</span>
						</template>
					</el-table-column>
					<el-table-column prop="zhiFuBaoName" label="支付宝名称">
						<template slot-scope="scope">
							<span>{{ scope.row.zhiFuBaoName ? scope.row.zhiFuBaoName : '未绑定' }}</span>
						</template>
					</el-table-column>
					<el-table-column prop="zhiFuBao" label="支付宝账号">
						<template slot-scope="scope">
							<span>{{ scope.row.zhiFuBao ? scope.row.zhiFuBao : '未绑定' }}</span>
						</template>
					</el-table-column>
					<el-table-column prop="wxImg" label="收款二维码" width="150">
						<template slot-scope="scope">
							<div v-if="scope.row.wxImg == null || scope.row.wxImg == ''">
								暂无收款二维码
							</div>
							<div v-else style="display:flex;flex-wrap: wrap;">
								<div style="margin: 2px;">
									<el-popover placement="top-start" title="" trigger="hover">
										<img style="width: 50px; height: 50px" :src="scope.row.wxImg" alt=""
											slot="reference">
										<img style="width: 300px; height: 300px" :src="scope.row.wxImg" alt="">
									</el-popover>
								</div>
							</div>
						</template>
					</el-table-column>
					<!-- <el-table-column prop="vipEndTime" label="会员到期时间" width="160"></el-table-column> -->
					<el-table-column prop="createTime" label="创建时间" width="160"></el-table-column>
					<el-table-column prop="state " label="状态">
						<template slot-scope="scope">
							<el-switch v-model="scope.row.status" @change="change(scope.row.status,scope.row.userId)"
								:active-value="openValue" :disabled="!isAuth('userList:delete')"
								:inactive-value="closeValue" active-color="#13ce66" inactive-color="#ff4949">
							</el-switch>
						</template>
					</el-table-column>
					<el-table-column fixed="right" label="操作" width="120">
						<template slot-scope="scope">
							<el-button size="mini" type="primary" @click="updates(scope.row)">用户详情</el-button>
							<!-- <el-button plain size="mini" type="primary" icon="document"
								@click="guanzhuClcik(scope.row)">一键关注
							</el-button> -->
							<!-- <el-button size="mini" type="warning" @click="zengsongVip(scope.row)" :disabled="!isAuth('userList:updateVip')" >赠送会员</el-button>
							<el-button size="mini" type="warning" @click="quxiaoVip(scope.row)" :disabled="!isAuth('userList:updateVip')" v-if="scope.row.isVip==1" plain>取消会员</el-button> -->
							<el-button size="mini" type="danger" :disabled="!isAuth('userList:delete')"
								@click="deleteuser(scope.row)">删除用户</el-button>
						</template>
					</el-table-column>
				</el-table>
				<div class="nf-pagination-wrap">
					<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
						:page-sizes="[5, 10, 15, 20]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
					</el-pagination>
				</div>
				</div>
			</el-tab-pane>

			<el-tab-pane label="资料用户" name="four">
				<div class="nf-table-card">
				<el-table v-loading="tableDataLoading" :data="tableData.list" height="600px">
					<el-table-column fixed prop="userId" label="编号" width="80"></el-table-column>
					<el-table-column fixed prop="userName" label="昵称" width="150">
						<template slot-scope="scope">
							<span style="color: #f56c6c;">{{ scope.row.userName ? scope.row.userName : '未绑定' }}</span>
						</template>
					</el-table-column>
					<el-table-column fixed prop="emailName" label="邮箱" width="150">
						<template slot-scope="scope">
							<span style="color: #f56c6c;">{{scope.row.emailName ? scope.row.emailName : '-'}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="isAuthentication" label="性别" width="80">
						<template slot-scope="scope">
							<span v-if="scope.row.sex==1">男</span>
							<span v-else-if="scope.row.sex==2">女</span>
							<span v-else>未设置</span>
						</template>
					</el-table-column>
					<el-table-column label="图像" width="80">
						<template slot-scope="scope">
							<img v-if="scope.row.avatar==null" src="~@/assets/img/avatar.png" alt="" width="40"
								height="40">
							<img v-else :src="scope.row.avatar" alt="" width="40" height="40">
						</template>
					</el-table-column>
					<el-table-column prop="phone" label="手机号">
						<template slot-scope="scope">
							<span style="color: #4f9dec;cursor: pointer;" @click="updates(scope.row)">
								{{ scope.row.phone ? scope.row.phone : '未绑定' }}
							</span>
						</template>
					</el-table-column>
					<el-table-column prop="age" label="年龄" width="80"></el-table-column>
					<el-table-column prop="content" label="自我介绍" width="200">
						<template slot-scope="scope">
							<span>{{scope.row.content?scope.row.content:'-'}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="photo" label="相册" width="200">
						<template slot-scope="scope">
							<div v-if="scope.row.photo == null || scope.row.photo == ''">
								暂无照片
							</div>
							<div v-else style="display:flex;flex-wrap: wrap;">
								<div style="margin: 2px;">
									<div v-if="scope.row.photo">
										<span v-for="(item,index) in scope.row.photo.split(',')">
											<el-popover placement="top-start" title="" trigger="hover">
												<img style="width: 50px; height: 50px;margin: 3px;" :src="item" alt=""
													slot="reference">
												<img style="width: 300px; height: auto" :src="item" alt="">
											</el-popover>
										</span>
									</div>
								</div>
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="platform" label="渠道来源">
						<template slot-scope="scope">
							<span>{{ scope.row.platform ? scope.row.platform : '-' }}</span>
						</template>
					</el-table-column>
					<el-table-column prop="rate" label="佣金比例" width="150">
						<template slot-scope="scope">
							<span>{{scope.row.rate?scope.row.rate:'0'}}</span>
							<el-button size="mini" :disabled="!isAuth('userList:updatebl')"
								style="color: #4f9dec;background: #fff;border: none;"
								@click="xiugai(scope.row,'rate')">修改</el-button>
							</span>
						</template>
					</el-table-column>
					<el-table-column prop="zhiRate" label="一级佣金比例" width="150">
						<template slot-scope="scope">
							<span>{{scope.row.zhiRate?scope.row.zhiRate:'0'}}</span>
							<el-button size="mini" :disabled="!isAuth('userList:updatebl')"
								style="color: #4f9dec;background: #fff;border: none;"
								@click="xiugai(scope.row,'zhiRate')">修改</el-button>
							</span>
						</template>
					</el-table-column>
					<el-table-column prop="feiRate" label="二级佣金比例" width="150">
						<template slot-scope="scope">
							<span>{{scope.row.feiRate?scope.row.feiRate:'0'}}</span>
							<el-button size="mini" :disabled="!isAuth('userList:updatebl')"
								style="color: #4f9dec;background: #fff;border: none;"
								@click="xiugai(scope.row,'feiRate')">修改</el-button>
							</span>
						</template>
					</el-table-column>
					<!-- <el-table-column prop="agentRate" label="代理佣金比例" width="150">
						<template slot-scope="scope">
							<span>{{scope.row.agentRate?scope.row.agentRate:'0'}}</span>
							<el-button size="mini" :disabled="!isAuth('userList:updatebl')"
								style="color: #4f9dec;background: #fff;border: none;"
								@click="xiugai(scope.row,'agentRate')">修改</el-button>
							</span>
						</template>
					</el-table-column> -->
					<el-table-column prop="consortiaGiftRate" label="礼物分成比例" width="150">
						<template slot-scope="scope">
							<span>{{scope.row.consortiaGiftRate?scope.row.consortiaGiftRate:'0'}}</span>
							<el-button size="mini" :disabled="!isAuth('userList:updatebl')"
								style="color: #4f9dec;background: #fff;border: none;"
								@click="xiugai(scope.row,'consortiaGiftRate')">修改</el-button>
							</span>
						</template>
					</el-table-column>
					<!-- <el-table-column prop="vipEndTime" label="会员到期时间" width="160"></el-table-column> -->
					<el-table-column prop="createTime" label="创建时间" width="160"></el-table-column>
					<el-table-column prop="state " label="状态">
						<template slot-scope="scope">
							<el-switch v-model="scope.row.status" @change="change(scope.row.status,scope.row.userId)"
								:active-value="openValue" :disabled="!isAuth('userList:delete')"
								:inactive-value="closeValue" active-color="#13ce66" inactive-color="#ff4949">
							</el-switch>
						</template>
					</el-table-column>
					<el-table-column fixed="right" label="操作" width="120">
						<template slot-scope="scope">
							<el-button size="mini" type="primary" @click="updates(scope.row)">用户详情</el-button>
							<!-- <el-button size="mini" type="warning" @click="zengsongVip(scope.row)" :disabled="!isAuth('userList:updateVip')" >赠送会员</el-button>
							<el-button size="mini" type="warning" @click="quxiaoVip(scope.row)" :disabled="!isAuth('userList:updateVip')" v-if="scope.row.isVip==1" plain>取消会员</el-button> -->
							<!-- <el-button plain size="mini" type="primary" icon="document"
								@click="guanzhuClcik(scope.row)">一键关注
							</el-button> -->
							<el-button size="mini" type="danger" :disabled="!isAuth('userList:delete')"
								@click="deleteuser(scope.row)">删除用户</el-button>
						</template>
					</el-table-column>
				</el-table>
				<div class="nf-pagination-wrap">
					<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
						:page-sizes="[5, 10, 15, 20]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
					</el-pagination>
				</div>
				</div>
			</el-tab-pane>

			<!-- 修改比例 -->
			<el-dialog :title="titleBl" :visible.sync="dialogFormVisible2" center>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">比例：</span>
					<el-input style="width:50%;" v-model="proportion" type="number" :min="0" :controls="false"
						:placeholder="titleBl"></el-input>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisible2 = false">取 消</el-button>
					<el-button type="primary" @click="StairNoticeTo2()">确 定</el-button>
				</div>
			</el-dialog>
			<!-- 批量修改活动用户 -->
			<el-dialog title="批量修改活动用户" :visible.sync="dialogFormVisible3" center>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">是否是活动用户：</span>
					<el-radio-group v-model="statusT">
						<el-radio :label="1">是</el-radio>
						<el-radio :label="2">否</el-radio>
					</el-radio-group>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisible3 = false">取 消</el-button>
					<el-button type="primary" @click="addmissionNoticeTo()">确 定</el-button>
				</div>
			</el-dialog>
			<!-- 修改比例 -->
			<el-dialog title="赠送会员" :visible.sync="dialogFormVisibleZs" center>
				<!-- <div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">类型：</span>
					<el-radio-group v-model="type">
						<el-radio :label="1">添加</el-radio>
						<el-radio :label="2">减少</el-radio>
					</el-radio-group>
				</div> -->
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">赠送天数：</span>
					<el-input style="width:50%;" v-model="proportion" type="number" :min="0" :controls="false"
						placeholder="请输入赠送天数"></el-input>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisibleZs = false">取 消</el-button>
					<el-button type="primary" @click="updateVip()">确 定</el-button>
				</div>
			</el-dialog>
			<!-- 平台用户 -->
			<el-dialog title="平台用户" :visible.sync="dialogFormVisible" center>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">用户列表：</span>
					<el-tag :key="j" v-for="(tag,j) in xtUserList" closable :disable-transitions="false"
						@close="handleClose1(tag,j)">
						{{tag.userName}}-{{tag.age}}-{{tag.sex==1?'男':'女'}}-{{tag.province}}{{tag.city}}
					</el-tag>
					<el-button class="button-new-tag" size="small" @click="handleInputConfirm()">添加</el-button>
				</div>


				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">昵称：</span>
					<el-input style="width:50%;" v-model="generateCount" type="text" :controls="false"
						placeholder="请输入昵称"></el-input>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">年龄：</span>
					<el-input style="width:50%;" v-model="age" type="text" :controls="false"
						placeholder="请输入年龄"></el-input>
				</div>

				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">性别：</span>
					<el-radio-group v-model="sex">
						<el-radio :label="1">男</el-radio>
						<el-radio :label="2">女</el-radio>
					</el-radio-group>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">地区：</span>
					<el-cascader style="width:50%" size="large" :options="options" ref="cascaderAddr"
						v-model="storeAddress" :placeholder="storeAddre" @change="handleChange55" :value="storeAddre">
					</el-cascader>
				</div>


				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisible = false">取 消</el-button>
					<el-button type="primary" @click="addUserBtn()">确 定</el-button>
				</div>
			</el-dialog>
			<el-dialog title="平台用户列表" :visible.sync="dialogFormVisiblePt" center width="75%">
				<div style="margin:10px;display: inline-block;">
					<span>性别:</span>
					<el-select v-model="sexY" style="width:150px;margin-left: 10px;" @change="selectPt()">
						<el-option v-for="item in sexList" :key="item.value" :label="item.title" :value="item.id">
						</el-option>
					</el-select>
				</div>
				<el-button style='margin:0 0 20px 20px;' size="mini" type="primary" icon="document" @click="xuanze()"
					:disabled="checkBoxDataYh.length <= 0 && isAuth('userList:update')">确认选择
				</el-button>
				<el-button style='margin:0 0 20px 20px;' size="mini" type="info" icon="document"
					@click="dialogFormVisiblePt=false">取消关闭
				</el-button>
				<el-table v-loading="tableDataLoadingPt" :data="tableDataUder.list" height="600px"
					@selection-change="changeFunYh">
					<el-table-column type="selection">
					</el-table-column>
					<el-table-column fixed prop="userId" label="编号"></el-table-column>
					<el-table-column fixed prop="userName" label="昵称" width="150">
						<template slot-scope="scope">
							<span style="color: #f56c6c;"
								@click="updates(scope.row)">{{ scope.row.userName ? scope.row.userName : '未绑定' }}</span>
						</template>
					</el-table-column>
					<el-table-column label="图像">
						<template slot-scope="scope">
							<img v-if="scope.row.avatar==null" src="~@/assets/img/avatar.png" alt="" width="40"
								height="40">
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
					<el-table-column label="图像">
						<template slot-scope="scope">
							<img v-if="scope.row.avatar==null" src="~@/assets/img/avatar.png" alt="" width="40"
								height="40">
							<img v-else :src="scope.row.avatar" alt="" width="40" height="40">
						</template>
					</el-table-column>
					<el-table-column prop="phone" label="手机号">
						<template slot-scope="scope">
							<span style="color: #4f9dec;cursor: pointer;">
								{{ scope.row.phone ? scope.row.phone : '未绑定' }}
							</span>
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
			<!-- 批量修改城市 -->
			<el-dialog title="批量修改城市" :visible.sync="dialogFormVisibleCity" center>
				<div style="margin-bottom: 10px;">
					<span style="width: 100px;display: inline-block;text-align: right;">地区：</span>
					<el-cascader style="width:50%" size="large" :options="options" ref="cascaderAddr"
						v-model="storeAddress" :placeholder="storeAddre" @change="handleChange55" :value="storeAddre">
					</el-cascader>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisibleCity = false">取 消</el-button>
					<el-button type="primary" @click="addmissionCityTo()">确 定</el-button>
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
				openValue: 1,
				closeValue: 2,
				state: 'false',
				limit: 10,
				page: 1,
				userName: '',
				inviterCode: '',
				isAuthentication: -1,
				isAgent: '',
				nickNam: '',
				phone: '',
				platform: '',
				isRelation: -1,
				isTuan: -1,
				value: '',
				member: '',
				payData: [],
				nickName: '',
				grade: '',
				name: '',
				activeName: 'first',
				tableDataLoading: true,
				dialogFormVisible2: false,
				tableData: [],
				platforms: [{
						value: '',
						label: '全部'
					}, {
						value: 'H5',
						label: 'H5'
					}, {
						value: 'APP',
						label: 'APP'
					},
					{
						value: '小程序',
						label: '小程序'
					}, {
						value: '系统',
						label: '系统'
					}
				],
				campus: '',
				homeData1: [],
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
				proportion: '',
				texts: '',
				userIdss: '',
				titleBl: '修改佣金比例',
				invitationCode: '',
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
				checkBoxData: [], //多选框选择的值
				statusT: '',
				dialogFormVisible3: false,
				dialogFormVisibleZs: false,
				isVip: '',
				proportion: '',
				type: 1,
				dialogFormVisible: false,
				generateCount: '',
				sex: 1,
				xtUserList: [],
				sysUser: '',
				curRowIndex: 0,

				tableDataUder: {},
				sexY: '',
				limitU: 10,
				pageU: 1,
				userName: '',
				dialogFormVisiblePt: false,
				tableDataLoadingPt: false,
				checkBoxDataYh: [],
				dialogFormVisibleCity: false,
				age: '',
				province: '', //省
				city: '', //市
				district: '', //区
				address: '', //详细地址
				latitude: '', //纬度
				longitude: '', //经度
				options: provinceAndCityData,
				storeAddress: [],
				storeAddre: '请选择城市',
				storeAddressT: [],
				cityT: '',
				provinceT: '',
				emailName: '',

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
				var now = new Date()
				var year = now.getFullYear() //得到年份
				var month = now.getMonth() - now.getMonth() //得到月份
				var date = now.getDate() - now.getDate() + 1 //得到日期
				var hh = now.getHours() < 10 ? "0" + now.getHours() : now.getHours();
				var mm = now.getMinutes() < 10 ? "0" + now.getMinutes() : now.getMinutes();
				var ss = now.getSeconds() < 10 ? "0" + now.getSeconds() : now.getSeconds();
				month = month + 1
				month = month.toString().padStart(2, '0')
				date = date.toString().padStart(2, '0')
				var defaultDate = `${year}-${month}-${date} ${hh}:${mm}:${ss}`
				return defaultDate
				this.$set(this.info, 'stockDate', defaultDate)
			},
			// tabs切换
			handleClick(tab, event) {
				this.page = 1
				this.limit = 10
				this.startTime = ''
				this.endTime = ''
				this.phone = ''
				if (tab._props.label == '全部用户') {
					this.member = ''
					this.isAuthentication = -1
					this.isAgent = ''
					this.sysUser = ''
					this.dataSelect()
				}
				if (tab._props.label == '会员用户') {
					this.member = 1
					this.isAuthentication = -1
					this.sysUser = ''
					this.dataSelect()
				}

				if (tab._props.label == '普通用户') {
					this.member = 0
					this.isAuthentication = 4
					this.isAgent = 0
					this.sysUser = ''
					this.dataSelect()
				}
				if (tab._props.label == '活动用户') {
					this.member = ''
					this.isAuthentication = 3
					this.sysUser = ''
					this.dataSelect()
				}
				if (tab._props.label == '资料用户') {
					this.member = ''
					this.isAuthentication = 5
					this.sysUser = ''
					this.dataSelect()
				}
				if (tab._props.label == '代理用户') {
					this.member = ''
					this.isAuthentication = -1
					this.sysUser = ''
					this.isAgent = 1
					this.dataSelect()
				}
				if (tab._props.label == '平台用户') {
					this.member = ''
					this.isAuthentication = -1
					this.isAgent = ''
					this.sysUser = 1
					this.dataSelect()
				}


			},
			// 状态
			change(val, userId) {
				this.$http({
					url: this.$http.adornUrl(`user/updateUserStatusByUserId?userId=${userId}`),
					method: 'get',
					data: this.$http.adornData({})
				}).then(({
					data
				}) => {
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
			// 详情跳转
			updates(row) {
				this.$router.push({
					path: '/userDetail',
					query: {
						userId: row.userId
					}
				})
			},
			// 详情跳转
			updates2(row) {
				// this.$router.push({
				// 	path: '/userDetail',
				// 	query: {
				// 		userId: row.superior
				// 	}
				// })
				this.$http({
					url: this.$http.adornUrl('user/selectUserByInvitationCode'),
					method: 'get',
					params: this.$http.adornParams({
						'invitationCode': row.inviterCode
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.$router.push({
							path: '/userDetail',
							query: {
								userId: data.data.userEntity.userId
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
				this.paySelect()
			},
			handleCurrentChange1(val) {
				this.page = val
				this.paySelect()
			},
			handleSizeChangeU(val) {
				this.limitU = val;
				this.dataSelectUser()
			},
			handleCurrentChangeU(val) {
				this.pageU = val;
				this.dataSelectUser()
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
			select2() {
				this.paySelect()
			},
			// 重置
			cleans() {
				this.page = 1
				this.startTime = ''
				this.endTime = ''
				this.userName = ''
				this.inviterCode = ''
				this.phone = ''
				this.sexT = ''
				this.cityT = ''
				this.provinceT = ''
				this.storeAddressT = []
				this.platform = ''
				this.emailName = ''
				this.dataSelect()
			},
			//删除用户
			deleteuser(row) {
				let delid = row.userId
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl(`user/deleteUserByUserId/${delid}`),
						method: 'post',
						params: this.$http.adornData({})
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.$message({
								message: '删除成功',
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
			},
			// 设置陪玩官
			updates1(row) {
				this.$confirm(`确定进行此操作?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('user/updateUserIsAuthentication'),
						method: 'get',
						params: this.$http.adornParams({
							'userId': row.userId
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
			},
			// 设置会员
			updates3(row) {
				this.$confirm(`确定要设置1个月会员?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('user/updateUserVip'),
						method: 'post',
						params: this.$http.adornParams({
							'userId': row.userId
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
			},
			// 获取社区数据列表
			homeSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('helpCampus/selectCampusList'),
					method: 'get',
					params: this.$http.adornParams({
						// 'page':this.page,
						// 'limit':this.limit,
						// 'content':this.content
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.homeData1 = returnData
				})
			},
			// 筛选信息
			animeDat2(state) {
				this.dataSelect()
			},
			// 获取数据列表
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('user/selectUserList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'isVip': this.member,
						'member': -1,
						'userName': this.userName,
						'inviterCode': this.inviterCode,
						'startTime': this.startTime,
						'endTime': this.endTime,
						'isAuthentication': this.isAuthentication,
						'phone': this.phone,
						'sex': this.sexT,
						'isAgent': this.isAgent,
						'sysUser': this.sysUser,
						'city': this.cityT,
						'province': this.provinceT,
						'platform': this.platform,
						'email': this.emailName,

					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.tableData = returnData
				})
			},
			xiugai(row, text) {
				this.titleBl = '修改佣金比例'
				if (text == 'rate') {
					this.proportion = row.rate
				}
				if (text == 'zhiRate') {
					this.proportion = row.zhiRate
				}
				if (text == 'feiRate') {
					this.proportion = row.feiRate
				}
				if (text == 'agentRate') {
					this.proportion = row.agentRate
				}
				if (text == 'consortiaGiftRate') {
					this.proportion = row.consortiaGiftRate
				}

				if (text == 'rate') {
					this.proportion = row.rate
				}

				if (text == 'consortiaOrdersRate') {
					this.titleBl = '订单抽成比例'
					this.proportion = row.consortiaOrdersRate
				}
				if (text == 'consortiaGiftRate') {
					this.titleBl = '礼物抽成比例'
					this.proportion = row.consortiaGiftRate
				}


				this.texts = text
				this.userIdss = row.userId
				this.dialogFormVisible2 = true
			},
			StairNoticeTo2() {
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
				datas.userId = this.userIdss
				this.$http({
					url: this.$http.adornUrl('user/updateUserByUserId'),
					method: 'post',
					data: this.$http.adornData(datas)
				}).then(({
					data
				}) => {
					console.log('data', data)
					this.$message({
						message: '修改成功',
						type: 'success',
						duration: 1500,
						onClose: () => {
							this.dialogFormVisible2 = false
							this.dataSelect()
						}
					})
				})
			},
			// 批量修改活动用户
			transferClcik() {
				this.statusT = ''
				this.dialogFormVisible3 = true

			},
			// 多选
			changeFun(val) {
				this.checkBoxData = val
			},
			// 确认修改活动用户
			addmissionNoticeTo(id) {
				if (this.statusT == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请选择是否是活动用户',
						type: 'warning'
					});
					return
				}
				let _this = this
				var ids = id ? [id] : this.checkBoxData.map(item => {
					return item.userId
				})
				console.log('this.ids', ids)

				_this.$http({
					url: _this.$http.adornUrl('user/updateUsers'),
					method: 'post',
					params: _this.$http.adornParams({
						'ids': ids.toString(),
						'status': _this.statusT
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						_this.dialogFormVisible3 = false
						_this.$message({
							title: '提示',
							duration: 1800,
							message: '操作成功',
							type: 'success',
							onClose: () => {

								_this.dataSelect()
							}
						})
					} else {
						_this.$message({
							title: '提示',
							duration: 1800,
							message: data.msg,
							type: 'error'
						})
						return
					}
				})
			},
			// 赠送会员弹框
			zengsongVip(row) {
				this.proportion = ''
				this.userIdss = row.userId
				this.dialogFormVisibleZs = true
			},
			// 赠送会员
			updateVip(row) {
				if (this.proportion === '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入赠送天数',
						type: 'warning'
					});
					return
				}
				this.$http({
					url: this.$http.adornUrl('admin/vipDetails/giveUserVip'),
					method: 'post',
					params: this.$http.adornParams({
						'userId': this.userIdss,
						'num': this.proportion,
						// 'type':this.type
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
								this.dialogFormVisibleZs = false
								this.dataSelect()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {
								this.dataSelect()
							}
						})
					}

				})
			},
			// 取消会员
			quxiaoVip(row) {
				this.$confirm(`确定要取消会员?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('admin/vipDetails/cancelUserVip'),
						method: 'post',
						// data: this.$http.adornData({
						params: this.$http.adornParams({
							'userId': row.userId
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
			},
			// 平台用户弹框
			addUser() {
				this.generateCount = ''
				this.sex = 1
				this.province = ''
				this.city = ''
				this.age = ''
				this.xtUserList = []
				this.storeAddress = []
				this.dialogFormVisible = true
			},
			// 确认添加用户
			addUserBtn() {
				if (this.xtUserList.length == 0) {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '添加列表不能为空',
						type: 'warning'
					})
					return
				}


				this.$http({
					url: this.$http.adornUrl('user/insertUserList'),
					method: 'post',
					data: this.$http.adornData(this.xtUserList)
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.$message({
							message: '添加成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dialogFormVisible = false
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
			handleInputConfirm(index, item) {
				if (this.generateCount == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '昵称不能为空',
						type: 'warning'
					});
					return
				}
				if (this.age == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '年龄不能为空',
						type: 'warning'
					});
					return
				}
				if (this.province == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '地区不能为空',
						type: 'warning'
					});
					return
				}

				var datas = {
					userName: this.generateCount,
					sex: this.sex,
					province: this.province,
					city: this.city,
					age: this.age
				}
				this.xtUserList.push(datas)
				this.generateCount = ''
				this.province = ''
				this.city = ''
				this.age = ''
				this.sex = 1

			},
			handleClose1(tag, j) {
				this.xtUserList.splice(j, 1);
			},
			imgBtn(row, index) {
				this.curRowIndex = index
				this.userId = row.userId
			},
			// 图标上传
			handleAvatarSuccess3(file) {
				var imgurl = file.data
				this.tableData.list[this.curRowIndex].avatar = file.data
				console.log('this.valueData2', this.tableData.list[0].avatar)
				this.$http({
					url: this.$http.adornUrl('user/updateUserByUserId'),
					method: 'post',
					data: this.$http.adornData({
						'userId': this.userId,
						'avatar': imgurl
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
			// 修改城市
			selectCity(row) {
				this.$http({
					url: this.$http.adornUrl('user/updateUserByUserId'),
					method: 'post',
					data: this.$http.adornData({
						'userId': row.userId,
						'city': row.city,
						'province': row.province,
						'age': row.age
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
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {
								this.dataSelect()
							}
						})
					}
				})
			},
			// 批量关注弹框
			guanzhuClcik(row) {
				this.userId = row.userId
				this.userName = ''
				this.pageU = 1
				this.sexY = ''
				this.dataSelectUser()
				this.dialogFormVisiblePt = true
			},
			selectPt() {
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
						'sex': this.sexY,
						'isAgent': '',
						'sysUser': 1
					})
				}).then(({
					data
				}) => {
					let returnData = data.data
					this.tableDataUder = returnData
					this.tableDataLoadingPt = false
				})
			},
			// 确认选择用户
			xuanze(id) {
				let _this = this
				var ids = id ? [id] : this.checkBoxDataYh.map(item => {
					return item.userId
				})
				console.log('this.ids', ids)

				_this.$http({
					url: _this.$http.adornUrl('userFollow/insertUserAllFollow'),
					method: 'post',
					params: _this.$http.adornParams({
						'userIds': ids.toString(),
						'userId': _this.userId
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						_this.dialogFormVisiblePt = false
						_this.$message({
							title: '提示',
							duration: 1800,
							message: '操作成功',
							type: 'success',
							onClose: () => {

								_this.dataSelect()
							}
						})
					} else {
						_this.$message({
							title: '提示',
							duration: 1800,
							message: data.msg,
							type: 'error'
						})
						return
					}
				})



			},
			// 多选
			changeFunYh(val) {
				this.checkBoxDataYh = val
			},
			// 批量修改城市
			transferCity() {
				this.province = ''
				this.city = ''
				this.storeAddress = []
				this.dialogFormVisibleCity = true

			},
			// 获取省市区
			handleChange55(value) {
				value = this.$refs['cascaderAddr'].currentLabels
				this.province = value[0]
				this.city = value[1]
				// this.district = value[2]
				if (this.city == '市辖区') {
					this.city = this.province
				}

				console.log(this.$refs['cascaderAddr'].currentLabels)
			},
			// 获取省市区
			handleChange5(value) {
				value = this.$refs['cascaderAddr'].currentLabels
				this.provinceT = value[0]
				this.cityT = value[1]
				// this.district = value[2]
				if (this.cityT == '市辖区') {
					this.cityT = ''
				}
				this.page = 1
				this.dataSelect()
			},
			// 确认修改城市
			addmissionCityTo(id) {
				if (this.province == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请选择地区',
						type: 'warning'
					});
					return
				}
				let _this = this
				var ids = id ? [id] : this.checkBoxData.map(item => {
					return item.userId
				})
				console.log('this.ids', ids)
				for (var i in ids) {
					_this.$http({
						url: _this.$http.adornUrl('user/updateUserByUserId'),
						method: 'post',
						data: _this.$http.adornData({
							'userId': ids[i],
							'city': _this.generateCount,
							'province': _this.province,
						})
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							_this.dialogFormVisibleCity = false
							_this.$message({
								title: '提示',
								duration: 1800,
								message: '操作成功',
								type: 'success',
								onClose: () => {

									_this.dataSelect()
								}
							})
						} else {
							_this.$message({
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
		},
		mounted() {
			// this.homeSelect()
			this.dataSelect()
		}
	}
</script>

<style scoped>
	.nf-filter-input {
		width: 150px;
	}

	.nf-filter-input--wide {
		width: 200px;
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

	.nf-table-card .el-button + .el-button {
		margin-left: 0 !important;
		margin-top: 5px !important;
	}
</style>