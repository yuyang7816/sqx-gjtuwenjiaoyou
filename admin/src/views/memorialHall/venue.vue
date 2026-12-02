<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">圈子管理</span>
			<h2 class="nf-page-hero__title">圈子管理</h2>
			<p class="nf-page-hero__desc">管理平台圈子信息，支持按标题、状态、排序与时间范围筛选，可添加编辑、查看用户、动态、群组、商品与活动</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="refreshList">
				<el-form-item label="圈子标题">
					<el-input class="nf-filter-input" @keydown.enter.native="refreshList" clearable placeholder="请输入圈子标题"
						v-model="titleT"></el-input>
				</el-form-item>
				<el-form-item label="状态">
					<el-select v-model="statusT" class="nf-filter-select" @change="refreshList()">
						<el-option v-for="item in statesnum" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="排序筛选">
					<el-select v-model="sortT" class="nf-filter-select" @change="refreshList()">
						<el-option v-for="item in statesnump" :key="item.value" :label="item.label" :value="item.value">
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
					<el-button size="mini" type="primary" icon="el-icon-search" @click="refreshList">查询</el-button>
					<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="clear">重置</el-button>
					<el-button size="mini" type="primary" icon="el-icon-plus"
						:disabled="!isAuth('venue:add')" @click="amend()">添加</el-button>
				</el-form-item>
			</el-form>
		</div>

		<el-tabs v-model="activeName" @tab-click="handleClick" class="nf-tabs-bar">
			<el-tab-pane label="圈子列表" name="putong">
				<div class="nf-table-card">
				<el-table v-loading="tableDataLoadingKm" :data="tableDataKm.list">
					<el-table-column prop="circleId" fixed="left" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="circleName" fixed label="圈子标题">
					</el-table-column>
					<el-table-column prop="circleImg" label="圈子图片" width="200">
						<template slot-scope="scope">
							<div v-if="scope.row.circleImg">
								<div v-for="(item,index) in scope.row.circleImg.split(',')" :key="index"
									style="display: inline-block; margin: 3px;">
									<el-popover placement="top-start" title="" trigger="hover">
										<img style="width: 50px; height: 50px" :src="item" alt="" slot="reference">
										<img style="width: 300px; height: auto" :src="item" alt="">
									</el-popover>
								</div>
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="circleDesc" label="圈子描述" width="300">
						<template slot-scope="scope">
							<el-popover placement="top-start" title="" trigger="hover">
								<div style="display: -webkit-box;-webkit-box-orient: vertical;-webkit-line-clamp: 3;overflow: hidden;max-height:80px;"
									slot="reference">{{scope.row.circleDesc}}</div>
								<div style="width: 300px;">{{scope.row.circleDesc}}</div>
							</el-popover>
						</template>
					</el-table-column>
					<el-table-column prop="virtualPeopleCount" label="虚拟加入的人数">
					</el-table-column>
					<el-table-column prop="joinPeopleCount" label="加入的人数">
					</el-table-column>
					
					<el-table-column prop="contentCount" label="内容数量"></el-table-column>
					<el-table-column prop="createTime" label="创建时间">
					</el-table-column>
					<!-- <el-table-column label="圈子类型" fixed="right">
						<template slot-scope="scope">
							<span v-if="scope.row.circleType==1" style="color:#13ce66">公开</span>
							<span v-if="scope.row.circleType==2" style="color:#ff4949">私密</span>
							<el-switch v-model="scope.row.circleStatus" @change="change2(scope.row)"
								:active-value="openValue" :inactive-value="closeValue" active-color="#13ce66"
								inactive-color="#ff4949">
							</el-switch>
						</template>
					</el-table-column> -->
					<el-table-column label="状态" fixed="right">
						<template slot-scope="scope">
							<span v-if="scope.row.circleStatus==1" style="color:#13ce66">正常</span>
							<span v-if="scope.row.circleStatus==2" style="color:#ff4949">已封禁</span>
							<el-switch v-model="scope.row.circleStatus" @change="change2(scope.row)"
								:active-value="openValue" :inactive-value="closeValue" active-color="#13ce66"
								inactive-color="#ff4949">
							</el-switch>
						</template>
					</el-table-column>
					<el-table-column label="操作" width="180" fixed="right">
						<template slot-scope="scope">
							
							<el-button size="mini" type="warning" plain @click="neirongBtn(scope.row)"
								style="margin: 3px;">动态内容
							</el-button>
							<el-button size="mini" type="primary" :disabled="!isAuth('venue:update')"
								@click="amend(scope.row)" style="margin: 3px;">编辑
							</el-button>
							
							<el-button size="mini" type="primary" plain @click="userBtn(scope.row)"
								style="margin: 3px;">圈子用户
							</el-button>
							<el-button size="mini" type="danger" :disabled="!isAuth('venue:delete')"
								@click="deleteStairKm(scope.row)" style="margin: 3px;">删除
							</el-button>
							<el-button size="mini" type="warning" plain @click="qunzuBtn(scope.row)"
								style="margin: 3px;">群组列表
							</el-button>
							<el-button size="mini" type="primary"
								@click="amendhuodong(scope.row)" style="margin: 3px;">活动
							</el-button>
							<el-button size="mini" type="primary" plain @click="shopBtn(scope.row)"
								style="margin: 3px;">商品列表
							</el-button>
						</template>
					</el-table-column>
				</el-table>
				<div class="nf-pagination-wrap">
					<el-pagination @size-change="handleSizeChangeList" @current-change="handleCurrentChangeList"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next" :total="tableDataKm.total">
					</el-pagination>
				</div>
				</div>
			</el-tab-pane>
		</el-tabs>

			<!-- 修改 -->
			<el-dialog :title="titles" :visible.sync="dialogFormVisible" center width="80%">
				<el-form :model="form">
					<!-- <el-form-item label="用户昵称：" :label-width="formLabelWidth">
						<el-input v-model="adminUserName" style="width:65%;" @focus="userNameBtn(1)"
							placeholder="请选择用户"></el-input>
					</el-form-item> -->
					<el-form-item label="圈子名称：" :label-width="formLabelWidth">
						<el-input v-model="circleName" style="width:65%;" placeholder="请输入圈子名称"></el-input>
					</el-form-item>

					<el-form-item label="描述：" :label-width="formLabelWidth">
						<el-input v-model="circleDesc" style="width:65%;" type="textarea" :row="5"
							placeholder="请输入描述"></el-input>
					</el-form-item>
					<!-- <el-form-item label="圈子类型：" :label-width="formLabelWidth">
						<el-radio-group v-model="circleType">
							<el-radio :label="1">公开</el-radio>
							<el-radio :label="2">私密</el-radio>
						</el-radio-group>
					</el-form-item> -->
					<el-form-item label="虚拟加入的人数：" :label-width="formLabelWidth">
						<el-input v-model="virtualPeopleCount" style="width:65%;" placeholder="请输入虚拟加入的人数"></el-input>
					</el-form-item>

					<!--
					<el-form-item label="首页图：" :label-width="formLabelWidth">
						<div style=" width:148px;height:148px;border: 1px dashed #c0ccda;border-radius: 6px;text-align: center;line-height: 148px;">
							<el-upload class="avatar-uploader" v-model="form.goodTitleImg"
								:action="$http.adornUrlUp('alioss/upload')" :show-file-list="false"
								:on-success="handleAvatarSuccess5">
								<img v-if="form.goodTitleImg" :src="form.goodTitleImg" class="avatar"
									style="border-radius: 6px;width: 148px;height: 148px;" />
								<i v-else class="el-icon-plus avatar-uploader-icon iconss"></i>
							</el-upload>
						</div>
					</el-form-item> -->
					<div style="margin-bottom: 10px;flex-direction: row;display: flex;align-items: center;">
						<span style="width: 200px;display: inline-block;text-align: right;">轮播图：</span>
						<div style="display: flex;flex-wrap: wrap;margin: 0;">
							<div class="imgs" v-for="(item,index) in circleImg" :key="index">
								<img width="100%" class="images" height="100%" :src="item" alt="">
								<span class="dels">
									<i class="el-icon-delete" @click="dels(index)"></i>
								</span>
							</div>
							<div class="imgs" style="">
								<el-upload :action="$http.adornUrlUp('alioss/upload')" list-type="picture-card" :show-file-list="false"
								  :on-success="handleRemove"  :multiple="true">
								  <i class="el-icon-plus"></i>
								</el-upload>
							</div>
						</div>
						
					</div>
					<!-- <el-form-item label="轮播图：" :label-width="formLabelWidth" style="align-items: center;display: flex;align-items: center;">
						<div style="display: flex;flex-wrap: wrap;">
							<div class="imgs" v-for="(item,index) in circleImg" :key="index">
								<img width="100%" class="images" style="margin-right: 6px;" height="100%" :src="item"
									alt="">
								<span class="dels">
									<i class="el-icon-delete" @click="dels(index)"></i>
								</span>
							</div>
							<div class="imgs">
							  <el-upload :action="$http.adornUrlUp('alioss/upload')" list-type="picture-card" :show-file-list="false"
							    :on-success="handleRemove"  :multiple="true">
							    <i class="el-icon-plus"></i>
							  </el-upload>
							</div>
						</div>
					</el-form-item> -->
				</el-form>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisible = false">取 消</el-button>
					<el-button type="primary" @click="amendNoticeTo()">确 定</el-button>
				</div>
			</el-dialog>

			<!-- 圈子用户 -->
			<el-dialog title="圈子用户" :visible.sync="dialogFormVisibleUser" center width="70%">
				<div style="margin:5px;display: inline-block;">
					<span>昵称:</span>
					<el-input style="width: 150px;" @keydown.enter.native="selectqz" clearable placeholder="请输入昵称"
						v-model="nickName"></el-input>
				</div>&emsp;&emsp;
				<div style="margin:5px;display: inline-block;">
					<span>手机号:</span>
					<el-input style="width: 150px;" @keydown.enter.native="selectqz" clearable placeholder="请输入手机号"
						v-model="phone"></el-input>
				</div>&emsp;&emsp;
				<div style="margin:5px;display: inline-block;">
					<span>性别：</span>
					<el-select v-model="sex" style="width:150px;margin-left: 10px;" @change="selectqz()">
						<el-option v-for="item in sexnum" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>&nbsp;&nbsp;&nbsp;
				</div>
				<div style="display: inline-block;">
					<el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="selectqz">查询
					</el-button>
					<el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="cleansqz">重置
					</el-button>
					<el-button style='margin-left:15px;' size="mini" type="primary" icon="document"
						:disabled="!isAuth('venue:add')" @click="userNameBtn(2)">添加
					</el-button>
				</div>
				<el-table v-loading="tableDataLoadingUser" :data="tableDataUserQz.list">
					<el-table-column prop="userId" label="编号" width="80" fixed="left">
					</el-table-column>
					<el-table-column prop="userName" label="昵称" width="150">
						<template slot-scope="scope">
							<span style="color: #f56c6c;cursor: pointer;"
								@click="updates(scope.row.userId)">{{ scope.row.userName ? scope.row.userName : '未绑定' }}</span>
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
							<span style="color: #4f9dec;">
								{{ scope.row.phone ? scope.row.phone : '未绑定' }}
							</span>
						</template>
					</el-table-column>
					<el-table-column prop="sex" label="性别">
						<template slot-scope="scope">
							<span v-if="scope.row.sex==1">男</span>
							<span v-if="scope.row.sex==2">女</span>
						</template>
					</el-table-column>

					<el-table-column prop="createTime" label="创建时间" width="160"></el-table-column>
					<el-table-column prop="state " label="状态">
						<template slot-scope="scope">
							<span v-if="scope.row.status==1" style="color:#13ce66">正常</span>
							<span v-if="scope.row.status==2" style="color:#ff4949">已封禁</span>
						</template>
					</el-table-column>
					<el-table-column label="操作" width="100">
						<template slot-scope="scope">
							<el-button size="mini" type="danger" @click="userDeleteQz(scope.row)"
								style="margin: 3px;">移出圈子
							</el-button>
						</template>
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeYh" @current-change="handleCurrentChangeYh"
						:page-sizes="[10, 15, 20]" :page-size="limitUQ" :current-page="pageUQ"
						layout="total,sizes, prev, pager, next,jumper" :total="tableDataUserQz.totalCount">
					</el-pagination>
				</div>
			</el-dialog>
			<!-- 用户列表 -->
			<el-dialog title="用户列表" :visible.sync="dialogFormVisibleUserY" center width="70%">
				<div style="margin:5px;display: inline-block;">
					<span>用户类型：</span>
					<el-select v-model="sysUser" style="width:150px;margin-left: 10px;" @change="selectU()">
						<el-option v-for="item in sexnumLx" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>&nbsp;&nbsp;&nbsp;
				</div>
				<div style="margin:5px;display: inline-block;">
					<span>昵称:</span>
					<el-input style="width: 150px;" @keydown.enter.native="selectU" clearable placeholder="请输入昵称"
						v-model="nickName"></el-input>
				</div>&emsp;&emsp;
				<div style="margin:5px;display: inline-block;">
					<span>手机号:</span>
					<el-input style="width: 150px;" @keydown.enter.native="selectU" clearable placeholder="请输入手机号"
						v-model="phone"></el-input>
				</div>&emsp;&emsp;
				<div style="margin:5px;display: inline-block;">
					<span>性别：</span>
					<el-select v-model="sex" style="width:150px;margin-left: 10px;" @change="selectU()">
						<el-option v-for="item in sexnum" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>&nbsp;&nbsp;&nbsp;
				</div>
				<div style="display: inline-block;">
					<el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="selectU">查询
					</el-button>
					<el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="cleansU">重置
					</el-button>
					<el-button size="mini" type="primary" v-if="indexType==2"  :disabled="checkBoxDataYh.length <= 0 " @click="amendXzAdd2()"
						style="margin: 3px;">批量添加
					</el-button>
				</div>
				<el-table v-loading="tableDataLoadingUser2" :data="tableDataUser.list" @selection-change="changeFunYh">
					
					<el-table-column type="selection" v-if="indexType==2">
					</el-table-column>
					<el-table-column prop="userId" label="编号" width="80" fixed="left">
					</el-table-column>
					<el-table-column prop="userName" label="昵称" width="150">
						<template slot-scope="scope">
							<span style="color: #f56c6c;">{{ scope.row.userName ? scope.row.userName : '未绑定' }}</span>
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
							<span style="color: #4f9dec;cursor: pointer;" @click="updates(scope.row.userId)">
								{{ scope.row.phone ? scope.row.phone : '未绑定' }}
							</span>
						</template>
					</el-table-column>
					<el-table-column prop="sex" label="性别">
						<template slot-scope="scope">
							<span v-if="scope.row.sex==1">男</span>
							<span v-if="scope.row.sex==2">女</span>
						</template>
					</el-table-column>

					<el-table-column prop="createTime" label="创建时间" width="160"></el-table-column>
					<el-table-column prop="state " label="状态">
						<template slot-scope="scope">
							<span v-if="scope.row.status==1" style="color:#13ce66">正常</span>
							<span v-if="scope.row.status==2" style="color:#ff4949">已封禁</span>
						</template>
					</el-table-column>
					<el-table-column label="操作" width="100">
						<template slot-scope="scope">
							<el-button size="mini" type="primary" v-if="indexType==1" @click="amendXz(scope.row)"
								style="margin: 3px;">选择
							</el-button>
							<el-button size="mini" type="primary" v-if="indexType==2" @click="amendXzAdd(scope.row)"
								style="margin: 3px;">选择添加
							</el-button>
						</template>
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeY" @current-change="handleCurrentChangeY"
						:page-sizes="[10, 15, 20]" :page-size="limitU" :current-page="pageU"
						layout="total,sizes, prev, pager, next,jumper" :total="tableDataUser.totalCount">
					</el-pagination>
				</div>
			</el-dialog>
			<!-- 动态内容 -->
			<el-dialog title="动态内容" :visible.sync="dialogFormVisibleFbnr" center width="70%">
				<div style="margin:5px;display: inline-block;">
				  <span>状态：</span>
				  <el-select v-model="statusD" placeholder="请选择状态" style="width:150px;" @change="selectD()">
				    <el-option v-for="item in statusList" :key="item.value" :label="item.label" :value="item.value">
				    </el-option>
				  </el-select>&nbsp;&nbsp;&nbsp;&nbsp;
				</div>
				<div style="margin:5px;display: inline-block;">
				  <span>城市：</span>
				  <el-input style="width: 150px;" @keydown.enter.native="selectD" clearable placeholder="请输入城市"
				    v-model="cityD"></el-input>
				  &nbsp;&nbsp;&nbsp;&nbsp;
				</div>
				<div style="margin:5px;display: inline-block;">
				  <span>用户昵称：</span>
				  <el-input style="width: 150px;" @keydown.enter.native="selectD" clearable placeholder="请输入用户昵称"
				    v-model="nickNameD"></el-input>
				  &nbsp;&nbsp;&nbsp;&nbsp;
				</div>
				<div style="margin:5px;display: inline-block;">
				  <span>发布内容：</span>
				  <el-input style="width: 150px;" @keydown.enter.native="selectD" clearable placeholder="请输入发布内容"
				    v-model="contentD"></el-input>
				  &nbsp;&nbsp;&nbsp;&nbsp;
				</div>
				<div style="margin:5px;display: inline-block;">
				  <span>筛选类型：</span>
				  <el-select v-model="typesD" placeholder="请选择筛选类型" style="width:150px;" @change="selectD()">
				    <el-option v-for="item in typesList" :key="item.value" :label="item.label" :value="item.value">
				    </el-option>
				  </el-select>&nbsp;&nbsp;&nbsp;&nbsp;
				</div>
				<div style="margin:5px;display: inline-block;">
				  <span>是否推荐：</span>
				  <el-select v-model="isRecommendD" placeholder="请选择是否推荐" style="width:150px;" @change="selectD()">
				    <el-option v-for="item in isRecommendList" :key="item.value" :label="item.label" :value="item.value">
				    </el-option>
				  </el-select>&nbsp;&nbsp;&nbsp;&nbsp;
				</div>
				<div style="margin:5px;display: inline-block;">
				  <span>详细地址：</span>
				  <el-input style="width: 150px;" @keydown.enter.native="selectD" clearable placeholder="请输入详细地址"
				    v-model="addressD"></el-input>
				  &nbsp;&nbsp;&nbsp;&nbsp;
				</div>
				<div style="display: inline-block;">
				  <el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="selectD">查询
				  </el-button>
				  <el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="cleansD">重置
				  </el-button>
				</div>
				<el-table v-loading="tableDataLoadingFbnr" :data="tableDataDt.records">
					<el-table-column fixed prop="talkId" label="编号" width="50"></el-table-column>
					<el-table-column prop="nickName" label="用户昵称" width="120" fixed="left">
					  <template slot-scope="scope">
					    <span style="color: #4f9dec;cursor: pointer;"
					      @click="updates(scope.row.userId)">{{ scope.row.nickName?scope.row.nickName:'未绑定' }}</span>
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
					      <div
					        style="display: -webkit-box;-webkit-box-orient: vertical;-webkit-line-clamp: 3;overflow: hidden;max-height:80px;"
					        slot="reference">{{scope.row.content}}</div>
					      <div style="width: 300px;">{{scope.row.content}}</div>
					    </el-popover>
					  </template>
					</el-table-column>
					<el-table-column prop="imgUrl" label="发布图片" width="210">
					  <template slot-scope="scope">
					    <div v-if="scope.row.img">
					      <div v-for="(item,index) in scope.row.img.split(',')" style="display: inline-block;width: 60px;">
					        <el-popover placement="top-start" title="" trigger="hover">
					          <img style="width: 50px; height: 50px;margin-bottom: 10px;" :src="item" alt="" slot="reference">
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
					      <video style="width: 100px;height: 100px;" v-if="scope.row.videoUrl" :src="scope.row.videoUrl"
					        type="audio/wav" controls="controls"></video>
					
					      <span v-else>暂无视频</span>
					    </div>
					  </template>
					</el-table-column>
					<el-table-column prop="commentCount" label="评论次数" width="80" >
					</el-table-column>
					<el-table-column prop="goodCount" label="点赞次数" width="70"></el-table-column>
					<el-table-column prop="goodNum" label="虚拟点赞次数" width="70"  fixed="right">
					  <template slot-scope="scope">
					    <div>{{scope.row.goodNum?scope.row.goodNum:0}}</div>
					  </template>
					</el-table-column>
					<el-table-column prop="adminBrowseCount" label="总浏览数" width="70"></el-table-column>
					<el-table-column prop="totalBrowseCount" label="真实浏览数" width="70"></el-table-column>
					<el-table-column prop="virtualViewCount" label="虚拟浏览数" width="70"  fixed="right">
					  <template slot-scope="scope">
					    <div>{{scope.row.virtualViewCount?scope.row.virtualViewCount:0}}</div>
					  </template>
					</el-table-column>
					<el-table-column prop="popularValue" label="活力值" width="60"  fixed="right">
					  <template slot-scope="scope">
					    <div>{{scope.row.popularValue?scope.row.popularValue:0}}</div>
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
					<el-table-column prop="executeTime" label="自动发布时间" width="160">
					</el-table-column>
					<el-table-column prop="status" label="状态" width="70" fixed="right">
					  <template slot-scope="scope">
					    <span v-if="scope.row.status=='1'">待审核</span>
					    <span v-if="scope.row.status=='2'">已发布</span>
					    <span v-if="scope.row.status=='3'">已下架</span>
					    <span v-if="scope.row.status=='4'">待发布</span>
					
					    <span style="color: red;" v-if="scope.row.isDelete==1">(用户端已删除)</span>
					  </template>
					</el-table-column>
					<el-table-column prop="auditContent" label="审核/下架理由" width="180"></el-table-column>
					<el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
					<el-table-column label="操作" width="100" fixed="right">
					  <template slot-scope="scope">
					    <el-button size="mini" type="primary" @click="talkAbout(scope.row)" style="margin: 3px;">评论列表
					    </el-button>
					  </template>
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeNr" @current-change="handleCurrentChangeNr"
						:page-sizes="[10, 20, 30, 40]" :page-size="limitU" :current-page="pageU"
						layout="total,sizes, prev, pager, next,jumper" :total="tableDataDt.total">
					</el-pagination>
				</div>
			</el-dialog>
			<!-- 评论列表 -->
			<el-dialog title="评论列表" :visible.sync="dialogFormVisible1" center width="80%">
				<el-table v-loading="tableDataLoadingpl" :data="pinglunData.records">
					<el-table-column fixed prop="commentId" label="编号" width="80"></el-table-column>
					<el-table-column prop="nickName" label="评论用户" width="100">
					  <template slot-scope="scope">
					    <span style="color: #4f9dec;cursor: pointer;"
					      @click="updates(scope.row.userId)">{{ scope.row.nickName?scope.row.nickName:'未绑定' }}</span>
					  </template>
					</el-table-column>
					<el-table-column prop="imageUrl" label="用户头像" width="100">
					  <template slot-scope="scope">
					    <img :src="scope.row.imageUrl" alt="" width="80px" height="80">
					  </template>
					</el-table-column>
					<el-table-column prop="isRecommend" label="是否置顶" width="150" align="center">
					  <template slot-scope="scope">
					    <div style="color: #13ce66;" v-if="scope.row.isRecommend==1">已置顶</div>
					    <el-switch v-model="scope.row.isRecommend" @change="changeZd(scope.row.isRecommend,scope.row.commentId)"
					      :active-value="openValue" :inactive-value="closeValue" active-color="#13ce66" inactive-color="#ff4949">
					    </el-switch>
					  </template>
					</el-table-column>
					<el-table-column prop="content" label="评论内容" width="200">
					</el-table-column>
					<el-table-column prop="contentImg" label="图片" width="150">
					  <template slot-scope="scope">
					    <div v-if="scope.row.contentImg == null || scope.row.contentImg == ''">
					      暂无图片
					    </div>
					    <div v-if="scope.row.contentImg" style="display:flex;flex-wrap: wrap;">
					      <el-popover placement="top-start" title="" trigger="hover">
					        <img style="width: 50px; height: 50px" :src="scope.row.contentImg" alt="" slot="reference">
					        <img style="width: 200px; height: 200px" :src="scope.row.contentImg" alt="">
					      </el-popover>
					    </div>
					  </template>
					</el-table-column>
					<el-table-column prop="province" label="省份">
					</el-table-column>
					<el-table-column prop="goodCount" label="点赞次数" width="100"></el-table-column>
					<el-table-column prop="goodNum" label="虚拟点赞次数" width="100">
					  <template slot-scope="scope">
					    <div>{{scope.row.goodNum?scope.row.goodNum:0}}</div>
					  </template>
					</el-table-column>
					<el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
					<el-table-column label="操作" width="160">
					  <template slot-scope="scope">
					    <el-button size="mini" type="primary" @click="talkAboutEr(scope.row)" style="margin: 5px;">回复列表
					    </el-button>
					    
					  </template>
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
						:page-sizes="[10, 20, 30, 40]" :page-size="size" :current-page="pageP"
						layout="total,sizes, prev, pager, next,jumper" :total="pinglunData.total">
					</el-pagination>
				</div>
			</el-dialog>
			<!-- 回复列表 -->
			<el-dialog title="回复列表" :visible.sync="dialogFormVisibleHf" center width="80%">
			 <!-- <el-button style='margin-left:15px;' size="mini" :disabled="!isAuth('comments:add')" type="primary"
			    icon="document" @click="addNoticewz(2,3)">回复</el-button> -->
			  <el-table v-loading="tableDataLoadingHf" :data="pinglunDataHf.records">
			    <el-table-column prop="commentId" label="编号" width="80"></el-table-column>
			    <el-table-column prop="nickName" label="回复用户" width="100">
			    </el-table-column>
			    <el-table-column prop="imageUrl" label="用户头像" width="100">
			      <template slot-scope="scope">
			        <img v-if="scope.row.imageUrl" :src="scope.row.imageUrl" alt="" width="60px" height="60">
			      </template>
			    </el-table-column>
			   <el-table-column prop="byNickName" label="回复对象" width="100">
			    </el-table-column>
			    <el-table-column prop="byImageUrl" label="回复对象头像" width="100">
			      <template slot-scope="scope">
			        <img v-if="scope.row.byImageUrl" :src="scope.row.byImageUrl" alt="" width="60px" height="60">
			      </template>
			    </el-table-column>
			    <el-table-column prop="content" label="回复内容">
			    </el-table-column>
			    <el-table-column prop="contentImg" label="图片" width="150">
			      <template slot-scope="scope">
			        <div v-if="scope.row.contentImg == null || scope.row.contentImg == ''">
			          暂无图片
			        </div>
			        <div v-if="scope.row.contentImg" style="display:flex;flex-wrap: wrap;">
			          <el-popover placement="top-start" title="" trigger="hover">
			            <img style="width: 50px; height: 50px" :src="scope.row.contentImg" alt="" slot="reference">
			            <img style="width: 200px; height: 200px" :src="scope.row.contentImg" alt="">
			          </el-popover>
			        </div>
			      </template>
			    </el-table-column>
			    <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
			    <!-- <el-table-column label="操作" width="150">
			      <template slot-scope="scope">
			        <el-button size="mini" type="danger" :disabled="!isAuth('dynamic:delete')"
			          @click="pldeletesEr(scope.row)">删除</el-button>
			          <el-button size="mini" :disabled="!isAuth('comments:add')" type="primary"
			            icon="document" @click="addNoticewz(scope.row,4)">回复</el-button>
			      </template>
			    </el-table-column> -->
			  </el-table>
			  <div style="text-align: center;margin-top: 10px;">
			    <el-pagination @size-change="handleSizeChangeHf" @current-change="handleCurrentChangeHf"
			      :page-sizes="[10, 20, 30, 40]" :page-size="sizeHf" :current-page="pageHf"
			      layout="total,sizes, prev, pager, next,jumper" :total="pinglunDataHf.total">
			    </el-pagination>
			  </div>
			</el-dialog>
			<!-- 群组列表 -->
			<el-dialog title="群组列表" :visible.sync="dialogFormVisibleQzlb" center width="70%">
				<div style="margin:5px;display: inline-block;">
					<span>用户名称:</span>
					<el-input style="width: 150px;" @keydown.enter.native="selectQzlb" clearable placeholder="请输入用户名称"
						v-model="nickName"></el-input>
				</div>&emsp;&emsp;
				<div style="margin:5px;display: inline-block;">
					<span>用户手机号:</span>
					<el-input style="width: 150px;" @keydown.enter.native="selectQzlb" clearable placeholder="请输入用户手机号"
						v-model="phone"></el-input>
				</div>&emsp;&emsp;
				<div style="margin:5px;display: inline-block;">
				  <span>群名称：</span>
				  <el-input style="width: 160px;" @keydown.enter.native="selectQzlb" clearable placeholder="请输入群名称"
				    v-model="sex"></el-input>&nbsp;&nbsp;&nbsp;&nbsp;
				</div>
				<div style="display: inline-block;">
					<el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="selectQzlb">查询
					</el-button>
					<el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="cleansQzlb">重置
					</el-button>
				</div>
				<el-table v-loading="tableDataLoadingQzlb" :data="tableDataQzlb.list">
					<el-table-column fixed prop="payClassifyId" label="编号" width="50">
					   <template slot-scope="scope">
					     {{scope.$index+1}}
					   </template>
					</el-table-column>
					<el-table-column prop="groupId" label="ID" width="150">
					</el-table-column>
					<el-table-column prop="userName" label="用户名称" fixed="left">
					  <template slot-scope="scope">
					    <span style="color: #4f9dec;cursor: pointer;"
					      @click="updates(scope.row.userId)">{{ scope.row.userName?scope.row.userName:'未绑定' }}</span>
					  </template>
					</el-table-column>
					<el-table-column prop="phone" label="用户手机号">
					</el-table-column>
					<el-table-column prop="groupQrcode" label="群二维码" width="250">
					  <template slot-scope="scope">
					    <div v-if="scope.row.groupQrcode">
					      <div v-for="(item,index) in scope.row.groupQrcode.split(',')" style="display: inline-block;width: 60px;">
					        <el-popover placement="top-start" title="" trigger="hover">
					          <img style="width: 50px; height: 50px;margin-bottom: 10px;" :src="item" alt="" slot="reference">
					          <img style="width: 300px; height: auto" :src="item" alt="">
					        </el-popover>
					      </div>
					    </div>
					    <div v-else>暂无图片</div>
					  </template>
					</el-table-column>
					<el-table-column prop="typeName" label="群分类" fixed="left" width="150">
					</el-table-column>
					<el-table-column prop="groupName" label="群名称" fixed="left" width="150">
					</el-table-column>
					<el-table-column prop="groupCoverImg" label="群封面图" width="250">
					  <template slot-scope="scope">
					    <div v-if="scope.row.groupCoverImg">
					      <div v-for="(item,index) in scope.row.groupCoverImg.split(',')" style="display: inline-block;width: 60px;">
					        <el-popover placement="top-start" title="" trigger="hover">
					          <img style="width: 50px; height: 50px;margin-bottom: 10px;" :src="item" alt="" slot="reference">
					          <img style="width: 300px; height: auto" :src="item" alt="">
					        </el-popover>
					      </div>
					    </div>
					    <div v-else>暂无图片</div>
					  </template>
					</el-table-column>
					<el-table-column prop="detailsImgsDTO" label="群详情图" width="300">
					  <template slot-scope="scope">
					    <div v-if="scope.row.detailsImgsDTO.length>0">
					      <div v-for="(item,index) in scope.row.detailsImgsDTO" style="display: inline-block;width: 60px;">
					        <el-popover placement="top-start" title="" trigger="hover">
					          <img style="width: 50px; height: 50px;margin-bottom: 10px;" :src="item.groupImg" alt="" slot="reference">
					          <img style="width: 300px; height: auto" :src="item.groupImg" alt="">
					        </el-popover>
					      </div>
					    </div>
					    <div v-else>暂无图片</div>
					  </template>
					</el-table-column>
					<el-table-column prop="applyCondition" label="申请类型">
					  <template slot-scope="scope">
					      <span v-if="scope.row.applyCondition===0">免费</span>
					      <span v-if="scope.row.applyCondition===1">付费</span>
					    </template>
					</el-table-column>
					<el-table-column prop="groupCharge" label="群费用金额">
					</el-table-column>
					<el-table-column prop="groupProvince" label="省市区" width="150">
					  <template slot-scope="scope">
					  	{{scope.row.groupProvince}}{{scope.row.groupCity}}{{scope.row.groupRegion}}
					  </template>
					</el-table-column>
					<el-table-column prop="groupAddress" label="详细地址" width="150">
					</el-table-column>
					<el-table-column prop="peopleCount" label="群成员数量" width="150">
					</el-table-column>
					<el-table-column prop="peopleJoinCount" label="加入的总人数" width="80">
					</el-table-column>
					<el-table-column prop="realPeopleJoinCount" label="实际加入人数" width="80">
					</el-table-column>
					<el-table-column prop="virtualJoinCount" label="虚拟加入人数" width="110" align="center">
					  <template slot-scope="scope">
					    <div>{{scope.row.virtualJoinCount?scope.row.virtualJoinCount:0}}</div>
					    <span size="mini" :disabled="!isAuth('groupChat:update')"  style="margin: 5px;color: #3E8EF7;cursor: pointer;"
					      @click="updateBtn(scope.row,4)">修改
					    </span>
					  </template>
					</el-table-column>
					
					<el-table-column prop="viewCount" label="浏览次数" width="80">
					</el-table-column>
					<el-table-column prop="dayCount" label="创建天数" width="80">
					</el-table-column>
					<el-table-column prop="auditRemark" label="审核备注" width="150">
					</el-table-column>
					<el-table-column prop="remark" label="备注" width="150">
					</el-table-column>
					<el-table-column prop="groupAuditStatus" label="审核状态" fixed="right" width="80">
					  <template slot-scope="scope">
					      <span v-if="scope.row.groupAuditStatus===0" style="color: #999;">待审核</span>
					      <span v-if="scope.row.groupAuditStatus===1" style="color: #13ce66;">已通过</span>
					      <span v-if="scope.row.groupAuditStatus===2" style="color: #ff4949;">已拒绝</span>
					    </template>
					</el-table-column>
					<el-table-column prop="groupStatus" label="群状态" fixed="right" width="80">
					  <template slot-scope="scope">
					    <span v-if="scope.row.groupStatus===0" style="color: #13ce66;">正常</span>
					    <span v-if="scope.row.groupStatus===1" style="color: #ff4949;">禁用</span>
					    <span v-if="scope.row.groupStatus===2" style="color: #999;">过期</span>
					    <span v-if="scope.row.groupStatus===3" style="color: orangered;">人数已达最大</span>
					  </template>
					</el-table-column>
					<el-table-column prop="createTime" label="创建时间" width="160">
					</el-table-column>
					<el-table-column label="操作" width="180"  fixed="right">
						<template slot-scope="scope">
					    <el-button size="mini" type="primary"  plain style="margin: 3px;"
					    	@click="mobanBtn(scope.row)">加群用户
					    </el-button>
						</template>
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeQzlb" @current-change="handleCurrentChangeQzlb"
						:page-sizes="[10, 20, 30, 40]" :page-size="limitU" :current-page="pageU"
						layout="total,sizes, prev, pager, next,jumper" :total="tableDataQzlb.total">
					</el-pagination>
				</div>
			</el-dialog>
			<!-- 群用户 -->
			<el-dialog title="群用户" :visible.sync="dialogFormVisibleMb" center width="80%">
			  <div>
			    <div style="margin:5px;display: inline-block;">
			      <span>用户名称：</span>
			      <el-input style="width: 160px;" @keydown.enter.native="shauxinMb" clearable placeholder="请输入用户名称"
			        v-model="nickNameT"></el-input>&nbsp;&nbsp;&nbsp;&nbsp;
			    </div>
			    <div style="margin:5px;display: inline-block;">
			      <span>用户手机号：</span>
			      <el-input style="width: 160px;" @keydown.enter.native="shauxinMb" clearable placeholder="请输入用户手机号"
			        v-model="phoneT"></el-input>&nbsp;&nbsp;&nbsp;&nbsp;
			    </div>
			    <div style="margin:5px;display: inline-block;">
			      <span>性别：</span>
			      <el-select v-model="sexT1" placeholder="请选择性别" style="width:150px;" @change="shauxinMb()">
			        <el-option v-for="(item,index) in sexlist1" :key="index" :label="item.label" :value="item.value">
			        </el-option>
			      </el-select>
			    </div>
			    <el-button style='margin: 10px 0;' size="mini" type="primary" plain
			    	icon="document" @click="shauxinMb">查询</el-button>
			    <el-button style='margin: 10px 0;' size="mini" type="primary" plain
			    	icon="document" @click="clearMb">重置</el-button>
			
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
			  	      <div v-for="(item,index) in scope.row.avatar.split(',')" style="display: inline-block;width: 60px;">
			  	        <el-popover placement="top-start" title="" trigger="hover">
			  	          <img style="width: 50px; height: 50px;margin-bottom: 10px;" :src="item" alt="" slot="reference">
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
			  	<el-table-column prop="payTime" label="加入时间">
			  	</el-table-column>
			  </el-table>
			  <div style="text-align: center;margin-top: 10px;">
			  	<el-pagination @size-change="handleSizeChangeMb" @current-change="handleCurrentChangeMb"
			  		:page-sizes="[10, 20, 30, 50, 100]" :page-size="limitMb" :current-page="pageMb"
			  		layout="total,sizes, prev, pager, next,jumper" :total="tableDataQyh.total">
			  	</el-pagination>
			  </div>
			</el-dialog>
			<!-- 商品列表 -->
			<el-dialog title="商品列表" :visible.sync="dialogFormVisibleSp" center width="70%">
				<div style="margin:5px;display: inline-block;">
					<span>用户名称:</span>
					<el-input style="width: 150px;" @keydown.enter.native="selectSp" clearable placeholder="请输入用户名称"
						v-model="nickName"></el-input>
				</div>&emsp;&emsp;
				<div style="margin:5px;display: inline-block;">
					<span>用户手机号:</span>
					<el-input style="width: 150px;" @keydown.enter.native="selectSp" clearable placeholder="请输入用户手机号"
						v-model="phone"></el-input>
				</div>&emsp;&emsp;
				<div style="margin:5px;display: inline-block;">
				  <span>群名称：</span>
				  <el-input style="width: 160px;" @keydown.enter.native="selectSp" clearable placeholder="请输入群名称"
				    v-model="sex"></el-input>&nbsp;&nbsp;&nbsp;&nbsp;
				</div>
				<div style="display: inline-block;">
					<el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="selectSp">查询
					</el-button>
					<el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="cleansSp">重置
					</el-button>
					<el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="shopadd">添加
					</el-button>
				</div>
				<el-table v-loading="tableDataLoadingSp" :data="tableDataSp.content">
					<el-table-column fixed prop="id" label="编号" width="80">
					</el-table-column>
					<el-table-column fixed prop="coverImg" label="商品图片">
						<template slot-scope="scope">
							<img :src="scope.row.coverImg" alt="" width="60" height="60">
						</template>
					</el-table-column>
					<el-table-column prop="type" label="商品类型">
						<template slot-scope="scope">
							<span v-if="scope.row.type == null">暂无分类</span>
							<span v-else>{{scope.row.type.name}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="title" label="商品标题" width="200">
					</el-table-column>
					<el-table-column prop="originalPrice" label="商品原价">
						<template slot-scope="scope">
							<span style="color: #f56c6c;">{{scope.row.originalPrice | numFilter}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="price" label="商品价格">
						<template slot-scope="scope">
							<span style="color: #f56c6c;">{{scope.row.price | numFilter}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="commissionPrice" label="佣金">
						<template slot-scope="scope">
							<span style="color: #f56c6c;">{{scope.row.commissionPrice | numFilter}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="sales" label="商品销量">
					</el-table-column>
					<el-table-column prop="buyReason" label="必买理由" width="200">
					</el-table-column>
					<el-table-column label="精选好物" width="120">
						<template slot-scope="scope">
							<span v-if="scope.row.isSelect == 0">否</span>
							<span v-if="scope.row.isSelect == 1">是</span>
						</template>
					</el-table-column>
					<el-table-column label="首页商品" width="120">
						<template slot-scope="scope">
							<span v-if="scope.row.homeGoods== 0">否</span>
							<span v-if="scope.row.homeGoods == 1">是</span>
						</template>
					</el-table-column>
					<el-table-column label="每日推荐" width="120">
						<template slot-scope="scope">
							<span v-if="scope.row.isRecommend== 0">否</span>
							<span v-if="scope.row.isRecommend == 1">是</span>
						</template>
					</el-table-column>
					<el-table-column label="是否需要发货" width="150">
						<template slot-scope="scope">
							<span v-if="scope.row.isExpress == 2">虚拟商品无需发货</span>
							<span v-if="scope.row.isExpress == 1">普通商品需要发货</span>
							<span v-if="scope.row.isExpress == 3">门店核销无需发货</span>
						</template>
					</el-table-column>
					<el-table-column prop="status" label="商品状态">
						<template slot-scope="scope">
							<span style="color: #4f9dec;cursor: pointer;" v-if="scope.row.status === 1 ">上架</span>
							<span style="color: #4f9dec;cursor: pointer;" v-if="scope.row.status === 2 ">下架</span>
						</template>
					</el-table-column>
					<el-table-column prop="createAt" label="创建时间" width="160">
					</el-table-column>
					<el-table-column label="操作" width="100"  fixed="right">
						<template slot-scope="scope">
					    <el-button size="mini" type="primary"  plain style="margin: 3px;"
					    	@click="deleteBtn(scope.row)">移除
					    </el-button>
						</template>
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeSp" @current-change="handleCurrentChangeSp"
						:page-sizes="[10, 20, 30, 40]" :page-size="limitU" :current-page="pageU"
						layout="total,sizes, prev, pager, next,jumper" :total="tableDataSp.totalElements">
					</el-pagination>
				</div>
			</el-dialog>
			<!-- 商品列表 -->
			<el-dialog title="自营商品列表" :visible.sync="dialogFormVisibleShop" center width="80%">
				<div style="margin:5px;display: inline-block;">
					<span>用户名称:</span>
					<el-input style="width: 150px;" @keydown.enter.native="selectShop" clearable placeholder="请输入用户名称"
						v-model="nickNameShop"></el-input>
				</div>&emsp;&emsp;
				<div style="margin:5px;display: inline-block;">
					<span>用户手机号:</span>
					<el-input style="width: 150px;" @keydown.enter.native="selectShop" clearable placeholder="请输入用户手机号"
						v-model="phoneShop"></el-input>
				</div>&emsp;&emsp;
				<div style="margin:5px;display: inline-block;">
				  <span>群名称：</span>
				  <el-input style="width: 160px;" @keydown.enter.native="selectShop" clearable placeholder="请输入群名称"
				    v-model="sexShop"></el-input>&nbsp;&nbsp;&nbsp;&nbsp;
				</div>
				<div style="display: inline-block;">
					<el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="selectShop">查询
					</el-button>
					<el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="cleansShop">重置
					</el-button>
				</div>
				<el-table v-loading="tableDataLoadingShop" :data="tableDataShop.content">
					<el-table-column fixed prop="id" label="编号" width="80">
					</el-table-column>
					<el-table-column fixed prop="coverImg" label="商品图片">
						<template slot-scope="scope">
							<img :src="scope.row.coverImg" alt="" width="60" height="60">
						</template>
					</el-table-column>
					<el-table-column prop="type" label="商品类型">
						<template slot-scope="scope">
							<span v-if="scope.row.type == null">暂无分类</span>
							<span v-else>{{scope.row.type.name}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="title" label="商品标题" width="200">
					</el-table-column>
					<el-table-column prop="originalPrice" label="商品原价">
						<template slot-scope="scope">
							<span style="color: #f56c6c;">{{scope.row.originalPrice | numFilter}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="price" label="商品价格">
						<template slot-scope="scope">
							<span style="color: #f56c6c;">{{scope.row.price | numFilter}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="commissionPrice" label="佣金">
						<template slot-scope="scope">
							<span style="color: #f56c6c;">{{scope.row.commissionPrice | numFilter}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="sales" label="商品销量">
					</el-table-column>
					<el-table-column prop="buyReason" label="必买理由" width="200">
					</el-table-column>
					<el-table-column label="精选好物" width="120">
						<template slot-scope="scope">
							<span v-if="scope.row.isSelect == 0">否</span>
							<span v-if="scope.row.isSelect == 1">是</span>
						</template>
					</el-table-column>
					<el-table-column label="首页商品" width="120">
						<template slot-scope="scope">
							<span v-if="scope.row.homeGoods== 0">否</span>
							<span v-if="scope.row.homeGoods == 1">是</span>
						</template>
					</el-table-column>
					<el-table-column label="每日推荐" width="120">
						<template slot-scope="scope">
							<span v-if="scope.row.isRecommend== 0">否</span>
							<span v-if="scope.row.isRecommend == 1">是</span>
						</template>
					</el-table-column>
					<el-table-column label="是否需要发货" width="150">
						<template slot-scope="scope">
							<span v-if="scope.row.isExpress == 2">虚拟商品无需发货</span>
							<span v-if="scope.row.isExpress == 1">普通商品需要发货</span>
							<span v-if="scope.row.isExpress == 3">门店核销无需发货</span>
						</template>
					</el-table-column>
					<el-table-column prop="status" label="商品状态">
						<template slot-scope="scope">
							<span style="color: #4f9dec;cursor: pointer;" v-if="scope.row.status === 1 ">上架</span>
							<span style="color: #4f9dec;cursor: pointer;" v-if="scope.row.status === 2 ">下架</span>
						</template>
					</el-table-column>
					<el-table-column prop="createAt" label="创建时间" width="160">
					</el-table-column>
					<el-table-column label="操作" width="100"  fixed="right">
						<template slot-scope="scope">
					    <el-button size="mini" type="primary"  plain style="margin: 3px;"
					    	@click="addsBtn(scope.row)">添加
					    </el-button>
						</template>
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeShop" @current-change="handleCurrentChangeShop"
						:page-sizes="[10, 20, 30, 40]" :page-size="limitShop" :current-page="pageShop"
						layout="total,sizes, prev, pager, next,jumper" :total="tableDataShop.totalElements">
					</el-pagination>
				</div>
			</el-dialog>
			<!-- 活动列表 -->
			<el-dialog title="活动列表" :visible.sync="dialogFormVisibleHd" center width="80%">
				<div style="margin:5px;display: inline-block;">
					<span>发布人昵称:</span>
					<el-input style="width: 150px;" @keydown.enter.native="selectHd" clearable placeholder="请输入发布人昵称"
						v-model="nickName"></el-input>
				</div>&emsp;&emsp;
				<div style="margin:5px;display: inline-block;">
					<span>联系电话:</span>
					<el-input style="width: 150px;" @keydown.enter.native="selectHd" clearable placeholder="请输入联系电话"
						v-model="phone"></el-input>
				</div>&emsp;&emsp;
				<div style="margin:5px;display: inline-block;">
				  <span>活动名称：</span>
				  <el-input style="width: 160px;" @keydown.enter.native="selectHd" clearable placeholder="请输入活动名称"
				    v-model="sex"></el-input>&nbsp;&nbsp;&nbsp;&nbsp;
				</div>
				<div style="display: inline-block;">
					<el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="selectHd">查询
					</el-button>
					<el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="cleansHd">重置
					</el-button>
				</div>
				<el-table v-loading="tableDataLoadingHd" :data="tableDataHd.list">
					<el-table-column prop="activityId" label="编号" width="80" fixed="left">
					</el-table-column>
					<el-table-column prop="nickName" label="发布人昵称" fixed="left">
					  <template slot-scope="scope">
					    　<span style="color: #4f9dec;cursor: pointer;"
					      @click="updatesvideo(scope.row.userId)">{{scope.row.userName?scope.row.userName:'未绑定'}}</span>
					  </template>
					</el-table-column>
					<el-table-column prop="activityPhone" label="联系电话" width="100">
					</el-table-column>
					<el-table-column prop="activityType" label="活动分类">
					  <template slot-scope="scope">
					    <div v-if="scope.row.activityType==1">猫鼠游戏</div>
					    <div v-if="scope.row.activityType==2">其他活动</div>
					  </template>
					</el-table-column>
					<el-table-column prop="permissionScore" label="可见类型">
					 <template slot-scope="scope">
					   <div v-if="scope.row.permissionScore==1">所有人可见</div>
					   <div v-else-if="scope.row.permissionScore==2">仅自己可见</div>
					 </template>
					</el-table-column>
					<el-table-column prop="gameName" label="活动类型">
					</el-table-column>
					<el-table-column prop="activityName" label="活动名称" width="150">
					</el-table-column>
					<el-table-column prop="activityImg" label="主图" width="200">
					  <template slot-scope="scope">
					    <div v-if="scope.row.activityImg">
					      <div v-for="(item,index) in scope.row.activityImg.split(',')" :key="index"
					        style="display: inline-block; margin: 3px;">
					        <el-popover placement="top-start" title="" trigger="hover">
					          <img style="width: 50px; height: 50px" :src="item" alt="" slot="reference">
					          <img style="width: 300px; height: auto" :src="item" alt="">
					        </el-popover>
					      </div>
					    </div>
					
					  </template>
					</el-table-column>
					<el-table-column prop="activityDetailsImg" label="展示图" width="200">
					  <template slot-scope="scope">
					    <div v-if="scope.row.activityDetailsImg">
					      <div v-for="(item,index) in scope.row.activityDetailsImg.split(',')" :key="index"
					        style="display: inline-block; margin: 3px;">
					        <el-popover placement="top-start" title="" trigger="hover">
					          <img style="width: 50px; height: 50px" :src="item" alt="" slot="reference">
					          <img style="width: 300px; height: auto" :src="item" alt="">
					        </el-popover>
					      </div>
					    </div>
					  </template>
					</el-table-column>
					<el-table-column prop="groupCodeImg " label="群二维码" width="200">
					  <template slot-scope="scope">
					    <div v-if="scope.row.groupCodeImg ">
					      <div v-for="(item,index) in scope.row.groupCodeImg .split(',')" style="display: inline-block;width: 60px;">
					        <el-popover placement="top-start" title="" trigger="hover">
					          <img style="width: 50px; height: 50px;margin-bottom: 10px;" :src="item" alt="" slot="reference">
					          <img style="width: 300px; height: auto" :src="item" alt="">
					        </el-popover>
					      </div>
					    </div>
					    <div v-else>暂无图片</div>
					  </template>
					</el-table-column>
					<el-table-column prop="activityContent" label="活动规则" width="250">
					  <template slot-scope="scope">
					    <el-popover placement="top-start" title="" trigger="hover">
					      <div
					        style="display: -webkit-box;-webkit-box-orient: vertical;-webkit-line-clamp: 3;overflow: hidden;max-height:80px;"
					        slot="reference">{{scope.row.activityContent}}</div>
					      <div style="width: 300px;">{{scope.row.activityContent}}</div>
					    </el-popover>
					  </template>
					</el-table-column>
					<el-table-column prop="activityDetails" label="活动须知" width="250">
					  <template slot-scope="scope">
					    <el-popover placement="top-start" title="" trigger="hover">
					      <div
					        style="display: -webkit-box;-webkit-box-orient: vertical;-webkit-line-clamp: 3;overflow: hidden;max-height:80px;"
					        slot="reference">{{scope.row.activityDetails}}</div>
					      <div style="width: 300px;">{{scope.row.activityDetails}}</div>
					    </el-popover>
					  </template>
					</el-table-column>
					<el-table-column prop="activityDate" label="活动开始时间" width="100">
					</el-table-column>
					<el-table-column prop="activityEndTime" label="活动结束时间" width="100">
					  <template slot-scope="scope">
					    <span>{{scope.row.activityEndTime?scope.row.activityEndTime:'未设置'}}</span>
					  </template>
					</el-table-column>
					<el-table-column prop="activityProvince" label="活动地点" width="200">
					  <template slot-scope="scope">
					    <span>{{scope.row.activityProvince}}{{scope.row.activityCity}}{{scope.row.activityDistrict}}{{scope.row.activityAddress}}</span>
					  </template>
					</el-table-column>
					<el-table-column prop="activityLongitude" label="活动地点经纬度" width="180">
					  <template slot-scope="scope">
					    <div>经度：{{scope.row.activityLongitude}}</div>
					    <div>纬度：{{scope.row.activityLatitude}}</div>
					  </template>
					</el-table-column>
					<!--
					<el-table-column prop="maxDistance" label="最大距离(m)">
					</el-table-column> -->
					<el-table-column prop="counts" label="已报名人数">
					</el-table-column>
					<el-table-column prop="signCounts" label="已签到人数">
					</el-table-column>
					
					
					<el-table-column prop="isSex" label="是否限制男女">
					 <template slot-scope="scope">
					   <div v-if="scope.row.isSex==1">小哥哥</div>
					   <div v-else-if="scope.row.isSex==2">小姐姐</div>
					   <div v-else>不限制</div>
					 </template>
					</el-table-column>
					<el-table-column prop="giftMouseNum" label="活动人数" width="160">
					  <template slot-scope="scope">
					    <div v-if="scope.row.isSex==1">
					      <div>小哥哥人数：{{scope.row.activityMan}}</div>
					    </div>
					    <div v-else-if="scope.row.isSex==2">
					      <div>小姐姐人数：{{scope.row.activityGirl}}</div>
					    </div>
					    <div v-else>
					      <div>总人数：{{scope.row.activityGirl}}</div>
					    </div>
					  </template>
					</el-table-column>
					<el-table-column prop="activityEndDate" label="报名截止时间" width="160">
					</el-table-column>
					<el-table-column prop="price" label="活动费用">
					</el-table-column>
					<el-table-column prop="auditContent" label="审核理由" width="160">
					</el-table-column>
					<el-table-column prop="isTop" label="是否置顶" width="80" align="center" fixed='right'>
					  <template slot-scope="scope">
					    <div style="color: #13ce66;" v-if="scope.row.isTop==1">已置顶</div>
						<div style="color: #ff4949;" v-else>未置顶</div>
					  </template>
					</el-table-column>
					<el-table-column prop="status" label="状态" width="80" fixed='right'>
					  <template slot-scope="scope">
					    <span style="color: #4f9dec;" v-if="scope.row.status === 1 ">报名中</span>
					    <span style="color: #13ce66;" v-if="scope.row.status === 2 ">进行中</span>
					    <span style="color: #ff4949;" v-if="scope.row.status === 3 ">已结束</span>
					    <span style="color: #999;" v-if="scope.row.status === 5 ">已取消</span>
					    <span style="color: orange;" v-if="scope.row.status === 6 ">待开始</span>
					    <span style="color: #ff4949;" v-if="scope.row.status === 7 ">待审核</span>
					    <span style="color: #999;" v-if="scope.row.status === 8 ">已拒绝</span>
					
					  </template>
					</el-table-column>
					<el-table-column prop="createTime" label="创建时间" width="160">
					</el-table-column>
					<!-- <el-table-column label="操作" width="100"  fixed="right">
						<template slot-scope="scope">
					    <el-button size="mini" type="primary"  plain style="margin: 3px;"
					    	@click="addsBtn(scope.row)">添加
					    </el-button>
						</template>
					</el-table-column> -->
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChangeHd" @current-change="handleCurrentChangeHd"
						:page-sizes="[10, 20, 30, 40]" :page-size="limitU" :current-page="pageU"
						layout="total,sizes, prev, pager, next,jumper" :total="tableDataHd.totalCount">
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
				size: 10,
				pageP: 1,
				size1: 10,
				page1: 1,
				circleId: '',
				adminUserId: '',
				title: '',
				remarks: '',
				isEnable: 1, //是否启用0否 1是 2禁用
				groupImg: [],
				adminUserName: '',
				adminUserId: '',

				form: {},
				formLabelWidth: '200px',
				tableDataLoading: false,
				tableDataLoadingKm: false,
				dialogFormVisible: false,
				tableDataKm: {},
				activeName: 'putong',
				couponIssueNameT: '',
				titles: '添加',
				dialogFormVisible3: false,
				adminUserNameT: '',
				titleT: '',
				statusT: '',
				circleTypeT:'',
				startTime:'',
				endTime:'',
				sortT: '',
				status: '',
				statesnum: [{
						label: '全部',
						value: ''
					},
					{
						label: '禁用',
						value: 2
					},
					{
						label: '正常',
						value: 1
					},
				],
				statesnump: [{
						label: '全部',
						value: ''
					},
					{
						label: '圈子人数',
						value: 1
					},
					{
						label: '动态数量',
						value: 2
					},

				],
				statesnump1: [{
						label: '全部',
						value: ''
					},
					{
						label: '公开',
						value: 1
					},
					{
						label: '私密',
						value: 2
					},
				
				],
				openValue: 1,
				closeValue: 2,

				dialogFormVisibleUser: false,
				tableDataLoadingUser: false,
				tableDataLoadingUser2:false,
				tableDataUser: {},
				tableDataDt:{},
				tableDataUserQz: {},
				limitU: 10,
				pageU: 1,
				limitUQ: 10,
				pageUQ: 1,
				nickName: '',
				phone: '',
				sex: '',
				sexnum: [{
						label: '全部',
						value: ''
					},
					{
						label: '男',
						value: 1
					},
					{
						label: '女',
						value: 2
					},
				],
				sysUser:'',
				sexnumLx:[
					{
							label: '全部',
							value: ''
						},
						{
							label: '真实用户',
							value: 0
						},
						{
							label: '虚拟用户',
							value: 1
						},
						
				],
				dialogFormVisibleUserY: false,
				dialogFormVisibleFbnr: false,
				tableDataLoadingFbnr:false,
				dialogFormVisible1: false,
				talkId: '',
				pinglunData: {},
				tableDataLoadingpl: false,
				indexType: 1,



				circleName: '', //圈子名称
				circleDesc: '', //描述
				circleStatus: 1, //状态 1正常 2已封禁
				circleType: 1, //圈子类型 1公开 2私密
				circleImg: [], //图片
				joinPeopleCount: '', //加入的人数
				virtualPeopleCount: '', //虚拟加入的人数
				contentCount: '', //内容数量
				
				dialogFormVisibleHf: false,
				tableDataLoadingHf: false,
				pinglunDataHf: {},
				pageHf: 1,
				sizeHf: 10,
				parentId: 0,
				indexType: 1,
				commentId: '',
				openValue: 1,
				closeValue: 2,
				
				tableDataLoadingQzlb:false,
				dialogFormVisibleQzlb:false,
				tableDataQzlb:{},
				
				tableDataQyh:{},
				dialogFormVisibleMb:false,
				tableDataLoadingMb:false,
				pageMb: 1,
				limitMb: 10,
				nickNameT:'',
				phoneT:'',
				sexT1:'',
				sexlist1:[
				  {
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
				dialogFormVisibleSp:false,
				tableDataLoadingSp:false,
				tableDataSp:{},
				dialogFormVisibleShop:false,
				tableDataLoadingShop:false,
				tableDataShop:{},
				limitShop: 10,
				pageShop: 1,
				nickNameShop: '',
				phoneShop: '',
				sexShop: '',
				
				gambitIdD: '',
				gtitleD: '',
				statusD: '',
				addressD: '',
				cityD: '',
				nickNameD: '',
				contentD: '',
				typesD: '',
				isRecommendD: '',
				statusList: [{
				    value: 0,
				    label: '全部'
				  },
				  {
				    value: 1,
				    label: '待审核'
				  },
				  {
				    value: 2,
				    label: '已发布'
				  },
				  {
				    value: 3,
				    label: '已下架'
				  },
				  {
				    value: 4,
				    label: '待发布'
				  },
				],
				typesList: [{
				    value: '',
				    label: '全部'
				  },
				  {
				    value: 5,
				    label: '评论次数'
				  },
				  {
				    value: 4,
				    label: '点赞次数'
				  },
				  {
				    value: 6,
				    label: '浏览数'
				  },
				  {
				    value: 3,
				    label: '活力值'
				  },
				],
				isRecommendList:[
				  {
				      value: '',
				      label: '全部'
				    },
				    {
				      value: 1,
				      label: '是'
				    },
				    {
				      value: null,
				      label: '否'
				    },
				],
				checkBoxDataYh:[],
				dialogFormVisibleHd:false,
				tableDataLoadingHd:false,
				tableDataHd:{},
			}
		},
		filters: {
			numFilter(value) {
				let realVal = ''
				if (!isNaN(value) && value !== '') {
					// 截取当前数据到小数点后三位
					let tempVal = parseFloat(value).toFixed(3)
					realVal = tempVal.substring(0, tempVal.length - 1)
				} else {
					realVal = '--'
				}
				return realVal
			}
		},
		methods: {
			// 详情跳转
			updates(userId) {
				if (userId) {
					this.$router.push({
						path: '/userDetail',
						query: {
							userId: userId
						}
					})
				}

			},
			handleSizeChangeList(val) {
				this.limit = val;
				this.dataSelectKm()
			},
			handleCurrentChangeList(val) {
				this.page = val;
				this.dataSelectKm()
			},
			handleSizeChangeNr(val) {
				this.limitU = val;
				this.dataSelectfbnr()
			},
			handleCurrentChangeNr(val) {
				this.pageU = val;
				this.dataSelectfbnr()
			},
			handleSizeChangeY(val) {
				this.limitU = val;
				this.dataSelectqzY()
			},
			handleCurrentChangeY(val) {
				this.pageU = val;
				this.dataSelectqzY()
			},
			handleSizeChangeYh(val) {
				this.limitUQ = val;
				this.dataSelectqz()
			},
			handleCurrentChangeYh(val) {
				this.pageUQ = val;
				this.dataSelectqz()
			},
			handleSizeChange1(val) {
				this.size = val
				this.pinglunSelect(this.talkId)
			},
			handleCurrentChange1(val) {
				this.pageP = val
				this.pinglunSelect(this.talkId)
			},
			handleSizeChangeQzlb(val) {
				this.limitU = val;
				this.dataSelectQzlb()
			},
			handleCurrentChangeQzlb(val) {
				this.pageU = val;
				this.dataSelectQzlb()
			},
			handleSizeChangeSp(val) {
				this.limitU = val;
				this.dataSelectSp()
			},
			handleCurrentChangeSp(val) {
				this.pageU = val;
				this.dataSelectSp()
			},
			handleSizeChangeShop(val) {
				this.limitShop = val;
				this.dataSelectShop()
			},
			handleCurrentChangeShop(val) {
				this.pageShop = val;
				this.dataSelectShop()
			},
			handleSizeChangeHd(val) {
				this.limitU = val;
				this.dataSelectHd()
			},
			handleCurrentChangeHd(val) {
				this.pageU = val;
				this.dataSelectHd()
			},
			handleClick(tab, event) {
				this.limit = 10
				this.page = 1

				if (tab._props.label == '圈子列表') {
					this.dataSelectKm()
				}
			},
			// 刷新
			refresh() {
				this.page = 1
				this.dataSelect()
			},
			// 添加、修改
			amend(row) {
				if (row) {
					this.titles = '修改'
					this.circleId = row.circleId
					this.circleName = row.circleName
					this.circleDesc = row.circleDesc
					this.virtualPeopleCount = row.virtualPeopleCount
					this.circleStatus = row.circleStatus
					this.circleType = row.circleType
					if (row.circleImg) {
						this.circleImg = row.circleImg.split(',')
					} else {
						this.circleImg = []
					}


				} else {
					this.titles = '添加'
					this.circleId = ''
					this.circleName = ''
					this.circleDesc = ''
					this.virtualPeopleCount = ''
					this.circleStatus = 1
					this.circleType = 1
					this.circleImg = []

				}
				this.dialogFormVisible = true
			},

			// 修改
			amendNoticeTo() {
				if (this.circleName === '') {
					this.$message({
						title: '提示',
						type: 'error',
						duration: 1800,
						message: '请输入圈子名称',
						type: 'warning'
					});
					return
				}
				if (this.circleDesc === '') {
					this.$message({
						title: '提示',
						type: 'error',
						duration: 1800,
						message: '请输入描述',
						type: 'warning'
					});
					return
				}
				if (this.virtualPeopleCount === '') {
					this.$message({
						title: '提示',
						type: 'error',
						duration: 1800,
						message: '请输入虚拟加入的人数',
						type: 'warning'
					});
					return
				}


				if (this.circleImg.length == 0) {
					this.$message({
						title: '提示',
						type: 'error',
						duration: 1800,
						message: '请上传图片',
						type: 'warning'
					});
					return
				}
				if(this.titles=='添加'){
					var url = 'admin/groupPlan/saveGroupPlan'
				}else{
					var url = 'admin/groupPlan/editGroupPlan'
				}

				this.$http({
					url: this.$http.adornUrl(url),
					method: 'post',
					data: this.$http.adornData({
						// params: this.$http.adornParams({
						'circleId': this.circleId,
						'virtualPeopleCount': this.virtualPeopleCount,
						'circleName': this.circleName,
						'circleDesc': this.circleDesc,
						'circleStatus': this.circleStatus,
						'circleImg': this.circleImg.toString(),
						'circleType':this.circleType,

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
								this.dataSelectKm()
							}
						})
						this.dialogFormVisible = false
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
			//删除
			deleteStair(row) {
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('admin/groupPlan/deletePlanGroup'),
						method: 'get',
						params: this.$http.adornParams({
							'circleId': row.circleId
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
									this.dataSelect()
								}
							})
						} else {
							this.$message({
								message: data.msg,
								type: 'error',
								duration: 1500,
								onClose: () => {
									this.dataSelect()
								}
							})
						}
					})
				}).catch(() => {})
			},
			refreshList() {
				this.page = 1
				this.dataSelectKm()
			},
			clear() {
				this.adminUserNameT = ''
				this.titleT = ''
				this.statusT = ''
				this.sortT = ''
				this.circleTypeT = ''
				this.startTime = ''
				this.endTime = ''
				this.page = 1
				this.dataSelectKm()
			},
			// 圈子列表
			dataSelectKm() {
				this.tableDataLoadingKm = true
				this.$http({
					url: this.$http.adornUrl('admin/groupPlan/groupPlanList'),
					method: 'post',
					data: this.$http.adornData({
						'pageNum': this.page,
						'pageSize': this.limit,
						// 'adminUserName': this.adminUserNameT,
						'circleName': this.titleT,
						'circleStatus': this.statusT,
						'circleType': this.circleTypeT,
						'startTime': this.startTime,
						'endTime': this.endTime,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoadingKm = false
					let returnData = data.data;
					this.tableDataKm = returnData

				})
			},
			// 导出
			excelStair() {
				// var endTime = this.endTime
				// if (this.endTime != '') {
				// 	endTime = this.endTime + " 23:59:59"
				// }
				this.$http({
					url: this.$http.adornUrl('admin/sdkInfo/excelCouponCardList'),
					method: 'get',
					responseType: 'blob',
					params: this.$http.adornParams({
						'couponCardNo': this.couponIssueNameT,
						'status': this.status,
						'couponCardTypeId': this.couponCardTypeId,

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
						elink.download = '订单列表.xlsx'
						elink.style.display = 'none'
						elink.href = url
						document.body.appendChild(elink)
						elink.click()
						document.body.removeChild(elink)
					}
				})
			},
			//删除
			deleteStairKm(row) {
				// var sdkIds = []
				// sdkIds.push(row.goodId)
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('admin/groupPlan/delGroupPlan/'+row.circleId),
						method: 'get',
						params: this.$http.adornParams({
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
									this.dataSelectKm()
								}
							})
						} else {
							this.$message({
								message: data.msg,
								type: 'error',
								duration: 1500,
								onClose: () => {
									this.dataSelectKm()
								}
							})
						}

					})
				}).catch(() => {})
			},

			// 圈子是否启用
			change2(row) {
				console.log('------------', row.circleId)
				this.$http({
					url: this.$http.adornUrl('admin/groupPlan/updateCircleStatus/'+row.circleId),
					method: 'get',
					params: this.$http.adornParams({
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
								this.dataSelectKm()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {
								this.dataSelectKm()
							}
						})
					}
				})
			},
			// 封面图片上传
			handleAvatarSuccess5(file) {
				this.form.goodTitleImg = file.data;
			},
			// 详情图片上传
			handleRemove(file) {
				console.log(file, this.img)
				this.circleImg.push(file.data);
			},
			// 删除详情图
			dels(index) {
				this.circleImg.splice(index, 1);
				console.log(this.form.goodImg)
			},
			// 用户列表弹框
			userBtn(row) {
				this.pageUQ = 1
				this.circleId = row.circleId
				this.dataSelectqz()
				this.dialogFormVisibleUser = true

			},
			// 获取数据列表
			dataSelectqz() {
				this.tableDataLoadingUser = true
				this.$http({
					url: this.$http.adornUrl('user/selectUserList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.pageUQ,
						'limit': this.limitUQ,
						'phone': this.phone,
						'userName': this.nickName,
						'avatar': '',
						'sex': this.sex,
						'status': '',
						'sysUser':'',
						'circleId': this.circleId,
					})
					
					// url: this.$http.adornUrl('admin/groupPeople/getGroupPeopleList'),
					// method: 'get',
					// params: this.$http.adornParams({
					// 	'page': this.pageU,
					// 	'limit': this.limitU,
					// 	'phone': this.phone,
					// 	'userName': this.nickName,
					// 	'avatar': '',
					// 	'sex': this.sex,
					// 	'status': '',
					// 	'circleId': this.circleId,
					// })
				}).then(({
					data
				}) => {
					this.tableDataLoadingUser = false
					let returnData = data.data
					this.tableDataUserQz = returnData
				})
			},
			selectqz() {
				this.pageUQ = 1
				this.dataSelectqz()
			},
			cleansqz() {
				this.phone = ''
				this.nickName = ''
				this.sex = ''
				this.pageUQ = 1
				this.dataSelectqz()
			},
			// 用户弹框
			userNameBtn(index) {
				this.indexType = index
				this.phone = ''
				this.nickName = ''
				this.sex = ''
				this.sysUser = ''
				this.pageU = 1
				this.dataSelectqzY()
				this.dialogFormVisibleUserY = true
			},
			// 获取数据列表
			dataSelectqzY() {
				this.tableDataLoadingUser2 = true
				this.$http({
					url: this.$http.adornUrl('user/selectUserList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.pageU,
						'limit': this.limitU,
						'phone': this.phone,
						'userName': this.nickName,
						'avatar': '',
						'sex': this.sex,
						'status': '',
						'sysUser':this.sysUser,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoadingUser2 = false
					let returnData = data.data
					this.tableDataUser = returnData
				})
			},
			selectU() {
				this.pageU = 1
				this.dataSelectqzY()
			},
			cleansU() {
				this.phone = ''
				this.nickName = ''
				this.sex = ''
				this.sysUser = ''
				this.pageU = 1
				this.dataSelectqzY()
			},
			// 选择用户
			amendXz(row) {
				this.adminUserName = row.userName
				this.adminUserId = row.userId

				this.dialogFormVisibleUserY = false
			},
			// 发布内容弹框
			neirongBtn(row) {
				this.pageU = 1
				this.circleId = row.circleId
				this.dataSelectfbnr()
				this.dialogFormVisibleFbnr = true

			},
			selectD() {
			  this.pageU = 1
			  this.dataSelectfbnr()
			},
			cleansD() {
			  this.pageU = 1
			  this.gambitIdD = ''
			  this.gtitleD = ''
			  this.statusD = ''
			  this.addressD = ''
			  this.cityD = ''
			  this.nickNameD = ''
			  this.contentD = ''
			  this.typesD = ''
			  this.isRecommendD = ''
			  this.dataSelectfbnr()
			},
			// 获取动态数据列表
			dataSelectfbnr() {
				this.tableDataLoadingFbnr = true
				this.$http({
					url: this.$http.adornUrl('gambit/selectTalkPage'),
					method: 'get',
					params: this.$http.adornParams({
					  'page': this.pageU - 1,
					  'size': this.limitU,
					  'gambitId': '',
					  'isDelete': 1,
					  'status': this.statusD,
					  'address':  this.addressD,
					  'city': this.cityD,
					  'userName':this.nickNameD,
					  'content': this.contentD,
					  'sort': this.typesD,
					  'isRecommend': this.isRecommendD,
					  'circleId': this.circleId,
					})
					
				}).then(({
					data
				}) => {
					this.tableDataLoadingFbnr = false
					let returnData = data.data
					this.tableDataDt = returnData.page
				})
			},
			// 谈论列表
			talkAbout(row) {
				this.pageP = 1
				this.talkId = row.talkId
				this.pinglunSelect(this.talkId)
				this.dialogFormVisible1 = true
			},
			// 获取评论数据
			pinglunSelect(talkId) {
				let gambitId = this.$route.query.gambitId
				this.tableDataLoadingpl = true
				this.$http({
					url: this.$http.adornUrl('gambit/selectCommentPageAdmin'),
					method: 'get',
					params: this.$http.adornParams({
					  'page': this.pageP,
					  'limit': this.size,
					  'talkId': talkId,
					  'parentId': 0
					})
				}).then(({
					data
				}) => {
					this.tableDataLoadingpl = false
					let returnData = data.data
					this.pinglunData = returnData
				})
			},
			// 添加用户到 圈子
			amendXzAdd(row) {
				this.$http({
					url: this.$http.adornUrl('admin/groupPlan/userJoinCircle'),
					method: 'post',
					// params: this.$http.adornParams({
					data: this.$http.adornData({
						'circleId': this.circleId,
						'businessId': row.userId,
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.dialogFormVisibleUserY = false
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dataSelectqz()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {
								this.dataSelectqz()
							}
						})
					}
				})
			},
			amendXzAdd2(id){
				var ids = id ? [id] : this.checkBoxDataYh.map(item => {
					return item.userId
				})
				console.log('this.ids', ids)
				for(var i in ids){
					this.$http({
						url: this.$http.adornUrl('admin/groupPlan/userJoinCircle'),
						method: 'post',
						// params: this.$http.adornParams({
						data: this.$http.adornData({
							'circleId': this.circleId,
							'businessId':ids[i],
						})
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.dialogFormVisibleUserY = false
							this.$message({
								message: '操作成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dataSelectqz()
								}
							})
						} else {
							this.$message({
								message: data.msg,
								type: 'warning',
								duration: 1500,
								onClose: () => {
									this.dataSelectqz()
								}
							})
						}
					})
				}
			},
			// 将用户移出圈子
			userDeleteQz(row) {

				this.$confirm(`确定要将用户移出圈子?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {

					this.$http({
						url: this.$http.adornUrl('admin/groupPlan/exitPlanGroup'),
						method: 'post',
						params: this.$http.adornParams({
							'circleId': this.circleId,
							'userId': row.userId
						})
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.$message({
								message: '移除成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dataSelectqz()
								}
							})
						} else {
							this.$message({
								message: data.msg,
								type: 'error',
								duration: 1500,
								onClose: () => {
									this.dataSelectqz()
								}
							})
						}

					})
				}).catch(() => {})
			},
			// 圈子用户是否封禁
			change(row) {
				this.$http({
					url: this.$http.adornUrl('admin/groupPeople/banGroupUser'),
					method: 'post',
					params: this.$http.adornParams({
						'circleId': this.circleId,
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
								this.dataSelectqz()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {
								this.dataSelectqz()
							}
						})
					}
				})
			},
			// 回复弹框
			talkAboutEr(row) {
			  // this.talkId = row.talkId
			
			  this.parentId = row.commentId
			  this.pinglunSelectHf()
			  this.dialogFormVisibleHf = true
			},
			// 获取回复数据
			pinglunSelectHf() {
			  let gambitId = this.$route.query.gambitId
			  this.tableDataLoadingHf = true
			  this.$http({
			    url: this.$http.adornUrl('gambit/selectCommentPageAdmin'),
			    method: 'get',
			    params: this.$http.adornParams({
			      'page': this.pageHf,
			      'limit': this.sizeHf,
			      'talkId': this.talkId,
			      'parentId': this.parentId,
			    })
			  }).then(({
			    data
			  }) => {
			    this.tableDataLoadingHf = false
			    let returnData = data.data
			    this.pinglunDataHf = returnData
			  })
			},
			handleSizeChangeHf(val) {
			  this.sizeHf = val
			  this.pinglunSelectHf()
			},
			handleCurrentChangeHf(val) {
			  this.pageHf = val
			  this.pinglunSelectHf()
			},
			// 群组列表 弹框
			qunzuBtn(row){
			this.pageU = 1
				this.circleId = row.circleId
				this.dataSelectQzlb()
				this.dialogFormVisibleQzlb = true
			
			},
			// 群组列表 数据
			dataSelectQzlb() {
				this.tableDataLoadingQzlb = true
				this.$http({
					url: this.$http.adornUrl('groupInfo/page'),
					method: 'post',
					data: this.$http.adornData({
					// params: this.$http.adornParams({
						'pageNum': this.pageU,
						'pageSize': this.limitU,
					  'userName':this.nickName,
					  'phone':this.phone,
					  'groupName':this.sex,
					  'groupStatus':'',
					  'typeId':'',
					  'groupAuditStatus':'',
					  'circleId':this.circleId,
					})
					
				}).then(({
					data
				}) => {
					this.tableDataLoadingQzlb = false
					let returnData = data.data
					this.tableDataQzlb = returnData
				})
			},
			selectQzlb() {
				this.pageU = 1
				this.dataSelectQzlb()
			},
			cleansQzlb() {
				this.phone = ''
				this.nickName = ''
				this.sex = ''
				this.pageU = 1
				this.dataSelectQzlb()
			},
			// 群用户 弹框
			mobanBtn(row){
			  this.typeId = row.groupId
			  this.pageMb = 1
			  this.dataSelectMb()
			  this.dialogFormVisibleMb = true
			},
			shauxinMb(){
			  this.pageMb = 1
			  this.dataSelectMb()
			},
			clearMb(){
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
			      'groupId':this.typeId,
			      'nickName':this.nickNameT,
			      'sex':this.sexT1,
			      'phone':this.phoneT,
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
			// 商品列表 弹框
			shopBtn(row){
			this.pageU = 1
				this.circleId = row.circleId
				this.dataSelectSp()
				this.dialogFormVisibleSp = true
			
			},
			// 商品列表 数据
			dataSelectSp() {
				this.tableDataLoadingSp = true
				this.$http({ 
					url: this.$http.adornUrl('goods/list'),
					method: 'get',
					// data: this.$http.adornData({
					params: this.$http.adornParams({
						'page': this.pageU-1,
						'size': this.limitU,
					  'title':this.nickName,
					  'type':this.phone,
					  'status':0,
					  'circleId':this.circleId,
					})
					
				}).then(({
					data
				}) => {
					this.tableDataLoadingSp = false
					let returnData = data.data
					this.tableDataSp = returnData
				})
			},
			selectSp() {
				this.pageU = 1
				this.dataSelectSp()
			},
			cleansSp() {
				this.phone = ''
				this.nickName = ''
				this.sex = ''
				this.pageU = 1
				this.dataSelectSp()
			},
			// 添加商品 弹框
			shopadd(){
				
			this.pageShop = 1
				this.dataSelectShop()
				this.dialogFormVisibleShop = true
			
			},
			// 商品列表 数据
			dataSelectShop() {
				this.tableDataLoadingShop = true
				this.$http({ 
					url: this.$http.adornUrl('goods/list'),
					method: 'get',
					// data: this.$http.adornData({
					params: this.$http.adornParams({
						'page': this.pageShop-1,
						'size': this.limitShop,
					  'title':this.nickNameShop,
					  'type':this.phoneShop,
					  'status':0,
					  'notcircleId':this.circleId,
					})
					
				}).then(({
					data
				}) => {
					this.tableDataLoadingShop = false
					let returnData = data.data
					this.tableDataShop = returnData
				})
			},
			selectShop() {
				this.pageShop = 1
				this.dataSelectShop()
			},
			cleansShop() {
				this.phoneShop = ''
				this.nickNameShop = ''
				this.sexShop = ''
				this.pageShop = 1
				this.dataSelectShop()
			},
			addsBtn(row){
				this.$http({
					url: this.$http.adornUrl('goods/updateGroupPlanGoods'),
					method: 'post',
					params: this.$http.adornParams({
						'circleId': this.circleId,
						'goodsId': row.id
					})
				}).then(({
					data
				}) => {
					if (data.status == 0) {
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dataSelectSp()
								this.dialogFormVisibleShop = false
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {
							}
						})
					}
				})
				
			},
			// 移除商品
			deleteBtn(row){
				this.$confirm(`确定要将商品移出圈子?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('goods/updateGroupPlanGoods'),
						method: 'post',
						params: this.$http.adornParams({
							'circleId': 0,
							'goodsId': row.id
						})
					}).then(({
						data
					}) => {
						if (data.status == 0) {
							this.$message({
								message: '移除成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dataSelectSp()
								}
							})
						} else {
							this.$message({
								message: data.msg,
								type: 'error',
								duration: 1500,
								onClose: () => {
								}
							})
						}
				
					})
				}).catch(() => {})
			},
			// 多选
			changeFunYh(val) {
				this.checkBoxDataYh = val
			},
			
			// 活动列表 弹框
			amendhuodong(row){
			this.pageU = 1
				this.circleId = row.circleId
				this.dataSelectHd()
				this.dialogFormVisibleHd = true
			
			},
			// 活动列表 数据
			dataSelectHd() {
				this.tableDataLoadingHd = true
				this.$http({ 
					url: this.$http.adornUrl('activity/selectActivityList'),
					method: 'get',
					params: this.$http.adornParams({
					  'page': this.pageU,
					  'limit': this.limitU,
					  'userName': this.nickName,
					  'phone': this.phone,
					  'status': '',
					  'activityName':'',
					  'city': '',
					  'activityType':'',
					  'gameId': '',
					  'time': '',
					  'permissionScore':'',
					  'groupPlanId':this.circleId,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoadingHd = false
					let returnData = data.data
					this.tableDataHd = returnData
				})
			},
			selectHd() {
				this.pageU = 1
				this.dataSelectHd()
			},
			cleansHd() {
				this.phone = ''
				this.nickName = ''
				this.sex = ''
				this.pageU = 1
				this.dataSelectHd()
			},
		},
		mounted() {
			this.adminUserId = this.$cookie.get('adminUserId')
			this.dataSelectKm()
		}
	};
</script>

<style scoped>
	.nf-filter-input {
		width: 150px;
	}

	.nf-filter-select {
		width: 150px;
	}

	.nf-filter-date {
		width: 160px;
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

	.nf-link-name {
		color: var(--nf-brand, #ff56b6);
		cursor: pointer;
	}

	.nf-link-name:hover {
		color: var(--nf-brand-deep, #ff23a0);
	}

	.nf-table-card .el-button + .el-button {
		margin-left: 0 !important;
		margin-top: 5px !important;
	}

	.imgs {
		position: relative;
		border-radius: 6px;
		width: 148px;
		height: 148px;
		margin-right: 10px;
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

	.bqList {
		padding: 4px 14px;
		margin: 4px;
		border: 1px solid #efefef;
		font-size: 12px;
		color: #999;
		border-radius: 4px;
		margin-right: 15px;
	}

	.delss {
		display: none;
		position: relative;
	}

	.delss .el-icon-delete {
		position: absolute;
		top: 0;
	}

	.bqList:hover .delss {
		display: initial;
		opacity: 0.5;

	}

	.tj {
		padding: 6px !important;
		margin: 4px;
		font-size: 12px;
		border: 1px solid #ccc;
		border-radius: 4px;
	}
	
</style>