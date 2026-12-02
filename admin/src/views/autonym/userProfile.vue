<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">交友管理</span>
			<h2 class="nf-page-hero__title">交友列表</h2>
			<p class="nf-page-hero__desc">管理用户交友资料发布，支持按状态、昵称、城市、性别与年龄筛选，可审核、修改与删除</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select1">
				<el-form-item label="状态">
					<el-select v-model="statusT" class="nf-filter-select" @change="select()">
						<el-option v-for="(item,index) in statesnum" :key="index" :label="item.label"
							:value="item.value">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="用户昵称">
					<el-input v-model="dataTitleT" class="nf-filter-input nf-filter-input--wide" placeholder="请输入用户昵称"
						@keydown.enter.native="select">
					</el-input>
				</el-form-item>
				<el-form-item label="所在城市">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入所在城市"
						v-model="cityT"></el-input>
				</el-form-item>
				<el-form-item label="性别">
					<el-select v-model="sexT" class="nf-filter-select" @change="select()">
						<el-option v-for="(item,index) in sexum" :key="index" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="年龄">
					<el-input class="nf-filter-input nf-filter-input--age" @keydown.enter.native="select" clearable
						placeholder="最小年龄" v-model="minAge"></el-input>
					<span class="nf-filter-sep">~</span>
					<el-input class="nf-filter-input nf-filter-input--age" @keydown.enter.native="select" clearable
						placeholder="最大年龄" v-model="maxAge"></el-input>
				</el-form-item>
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-search" @click="select1">查询</el-button>
					<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans">重置</el-button>
					<el-button size="mini" type="primary" icon="el-icon-plus" :disabled="!isAuth('autonym:add')"
						@click="addBtn()">添加</el-button>
				</el-form-item>
			</el-form>
		</div>

		<el-tabs v-model="activeName" @tab-click="handleClick" class="nf-tabs-bar">
			<el-tab-pane label="资料列表" name="first">
				<div class="nf-table-card">
				<el-table v-loading="tableDataLoading" :data="tableData.list" height="650">
					<el-table-column label="编号" prop="userIssueId" width="80" fixed="left">
					</el-table-column>
					<el-table-column label="是否推荐" prop="createTime" fixed="left">
						<template slot-scope="scope">
							<el-switch :disabled="!isAuth('autonym:update')" v-model="scope.row.isRecommend"
								active-color="#13ce66" inactive-color="#ff4949" :active-value="1" :inactive-value="2"
								@change="change(scope.row)">
							</el-switch>
						</template>
					</el-table-column>
					<!-- <el-table-column label="是否置顶" prop="isTop" fixed="left">
						<template slot-scope="scope">
							<span v-if="scope.row.isTop==1" style="color: #13ce66;">是</span>
							<span v-else style="color: #ff4949;">否</span>
						</template>
					</el-table-column> -->
					<el-table-column label="昵称" prop="userName">
						<template slot-scope="scope">
							<span class="nf-link-name" @click="updates(scope.row)">{{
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
									<img :src="item" alt="" style="width: 200px; height: auto">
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
							<el-switch :disabled="!isAuth('autonym:update')" v-model="scope.row.isVoiceChat"
								active-color="#13ce66" inactive-color="#ff4949" :active-value="1" :inactive-value="0"
								@change="change(scope.row)">
							</el-switch>
						</template>
					</el-table-column>
					<el-table-column label="是否开启视频聊天" prop="isVideoChat">
						<template slot-scope="scope">
							<el-switch :disabled="!isAuth('autonym:update')" v-model="scope.row.isVideoChat"
								active-color="#13ce66" inactive-color="#ff4949" :active-value="1" :inactive-value="0"
								@change="change(scope.row)">
							</el-switch>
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
					<!-- <el-table-column label="曝光天数" prop="day">
					</el-table-column>
					<el-table-column label="曝光失效时间" prop="endTime">
					</el-table-column>
					<el-table-column label="置顶天数" prop="topDay">
					</el-table-column>
					<el-table-column label="置顶失效时间" prop="topEndTime">
					</el-table-column> -->
					<el-table-column label="创建时间" prop="createTime">
					</el-table-column>
					<el-table-column label="状态" prop="status" fixed="right">
						<template slot-scope="scope">
							<span v-if="scope.row.status==1" style="color: #13ce66;">待审核</span>
							<span v-if="scope.row.status==2" style="color: #ff4949;">已通过</span>
							<span v-if="scope.row.status==3" style="color: #999;">已拒绝</span>
						</template>
					</el-table-column>
					<el-table-column fixed='right' label="操作" width="200">
						<template slot-scope="scope">
							<el-button :disabled="scope.row.status !== 1 || !isAuth('autonym:jujue')" size="mini"
								style='margin:5px;' type="primary" @click="refuseClick(scope.row)">
								审核
							</el-button>
							<!-- <el-button :disabled="scope.row.status !== 1 || !isAuth('autonym:tongguo')" size="mini"
								style='margin:5px;' type="primary" @click="passClicks(scope.row)">通过
							</el-button> -->


							<!-- <el-button size="mini" type="primary" plain style='margin:5px;'
								:disabled="!isAuth('autonym:fengjin')" @click="updateBans(scope.row)">修改曝光值</el-button> -->
							<el-button icon="document" size="mini" style='margin:5px;' type="primary"
								@click="addBtn(scope.row)" :disabled="!isAuth('autonym:update')">修改
							</el-button>

							<el-button icon="document" size="mini" plain style='margin:5px;' type="danger"
								@click="deleteBtn(scope.row)" :disabled="!isAuth('autonym:delete')">删除
							</el-button>
							<!-- <el-button size="mini" type="danger" style='margin:5px;'  v-if="scope.row.status == 2"
								:disabled="!isAuth('autonym:fengjin')" @click="updateBans(scope.row)">封禁</el-button>
							<el-button size="mini" type="danger" style='margin:5px;' plain v-if="scope.row.status == 4"
								:disabled="!isAuth('autonym:fengjin')" @click="updateBansJ(scope.row)">解封</el-button> -->
						</template>
					</el-table-column>
				</el-table>
				<div class="nf-pagination-wrap">
					<el-pagination :current-page="page" :page-size="limit" :page-sizes="[10, 20, 30, 50, 100]"
						:total="tableData.totalCount" layout="total,sizes, prev, pager, next,jumper"
						@size-change="handleSizeChange" @current-change="handleCurrentChange">
					</el-pagination>
				</div>
				</div>
			</el-tab-pane>
		</el-tabs>

		<!-- 审核拒绝弹框 -->
			<el-dialog :visible.sync="dialogFormVisible" center title="审核">
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">审核：</span>
					<el-radio-group v-model="status">
						<el-radio :label="2">通过</el-radio>
						<el-radio :label="3">拒绝</el-radio>
					</el-radio-group>
				</div>
				<div style="margin-bottom: 10px;" v-if="status==2&&isVoiceChat==1">
					<span style="width: 200px;display: inline-block;text-align: right;">语音聊天收费：</span>
					<el-input style="width:50%;" v-model="voiceChatPrice" type="number" placeholder="请输入语音聊天收费(分钟)"></el-input>
				</div>
				<div style="margin-left: 200px;color: red;margin-bottom: 20px;">* 语音聊天收费区间为：{{yuyinMin}} ~ {{yuyinMax}}</div>
				<div style="margin-bottom: 10px;" v-if="status==2&&isVideoChat==1">
					<span style="width: 200px;display: inline-block;text-align: right;">视频聊天收费：</span>
					<el-input style="width:50%;" v-model="videoChatPrice" type="number" placeholder="请输入视频聊天收费(分钟)"></el-input>
				</div>
				<div style="margin-left: 200px;color: red;margin-bottom: 20px;">* 视频聊天收费区间为：{{shipinMin}} ~ {{shipinMax}}</div>
				<div style="margin-bottom: 10px;">
					<span
						style="width: 200px;display: inline-block;text-align: right;position: relative;top: -70px;">审核理由：</span>
					<el-input v-model="content" :rows="4" placeholder="请输入审核理由" style="width:50%;" type="textarea">
					</el-input>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisible = false">取 消</el-button>
					<el-button type="primary" @click="refuseto()">确 定</el-button>
				</div>
			</el-dialog>
			<!-- 添加、修改弹框 -->
			<el-dialog :title="titles" :visible.sync="dialogFormVisibleR" center width="80%">
				<div style="margin-bottom: 10px;" v-if="userIssueId==''">
					<span style="width: 200px;display: inline-block;text-align: right;">发布人：</span>
					<el-input v-model="nickName1" @focus="userselect" style="width:50%;" placeholder="请选择发布人">
					</el-input>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">昵称：</span>
					<el-input style="width:50%;" v-model="realName" type="text" placeholder="请输入昵称"></el-input>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">性别：</span>
					<el-radio-group v-model="sex">
						<el-radio :label="1">男</el-radio>
						<el-radio :label="2">女</el-radio>
					</el-radio-group>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">生日：</span>
					<el-date-picker style="width: 50%;" v-model="birthday" align="right" type="date" format="yyyy-MM-dd"
						value-format="yyyy-MM-dd" placeholder="选择日期">
					</el-date-picker>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">身高：</span>
					<el-input style="width:50%;" v-model="userHeight" type="number" placeholder="请输入身高"></el-input>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">体重：</span>
					<el-input style="width:50%;" v-model="userWeight" type="number" placeholder="请输入体重"></el-input>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">学历：</span>
					<el-radio-group v-model="qualification">
						<el-radio v-for="(item,index) in xueliList" :key="index" :label="item">{{item}}</el-radio>
						
					</el-radio-group>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">职业：</span>
					<el-input style="width:50%;" v-model="occupation" placeholder="请输入职业"></el-input>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">公司：</span>
					<el-input style="width:50%;" v-model="corporation" placeholder="请输入公司"></el-input>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">月收入：</span>
					<el-radio-group v-model="monthlyIncome">
						<el-radio v-for="(item,index) in xinziList" :key="index" :label="item">{{item}}</el-radio>
						
					</el-radio-group>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">家乡：</span>
					<!-- <el-input style="width:50%;" v-model="userWeight" type="number" placeholder="请输入家乡"></el-input> -->
					<el-cascader style="width:50%" size="large" :options="options" ref="cascaderAddr" v-model="storeAddressJx"
					  :placeholder="storeAddreJx" @change="handleChange" :value="storeAddreJx">
					</el-cascader>
				</div>
				
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">婚姻状态：</span>
					<el-radio-group v-model="maritalStatus">
						<el-radio :label="1">未婚</el-radio>
						<el-radio :label="2">离异</el-radio>
						<el-radio :label="3">已婚</el-radio>
						<el-radio :label="4">丧偶</el-radio>
					</el-radio-group>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">是否有房产：</span>
					<el-radio-group v-model="isHouse">
						<el-radio :label="1">是</el-radio>
						<el-radio :label="0">否</el-radio>
					</el-radio-group>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">是否购车：</span>
					<el-radio-group v-model="isCar">
						<el-radio :label="1">是</el-radio>
						<el-radio :label="0">否</el-radio>
					</el-radio-group>
				</div>
				
				
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">是否高颜值：</span>
					<el-radio-group v-model="isBeautiful">
						<el-radio :label="1">是</el-radio>
						<el-radio :label="0">否</el-radio>
					</el-radio-group>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">是否特惠：</span>
					<el-radio-group v-model="isPreference">
						<el-radio :label="1">是</el-radio>
						<el-radio :label="0">否</el-radio>
					</el-radio-group>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">是否开启语音聊天：</span>
					<el-radio-group v-model="isVoiceChat">
						<el-radio :label="1">是</el-radio>
						<el-radio :label="0">否</el-radio>
					</el-radio-group>
				</div>
				<div style="margin-bottom: 10px;" v-if="isVoiceChat==1">
					<span style="width: 200px;display: inline-block;text-align: right;">语音聊天收费：</span>
					<el-input style="width:50%;" v-model="voiceChatPrice" type="number" placeholder="请输入语音聊天收费"></el-input>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">是否开启视频聊天：</span>
					<el-radio-group v-model="isVideoChat">
						<el-radio :label="1">是</el-radio>
						<el-radio :label="0">否</el-radio>
					</el-radio-group>
				</div>
				<div style="margin-bottom: 10px;" v-if="isVideoChat==1">
					<span style="width: 200px;display: inline-block;text-align: right;">视频聊天收费：</span>
					<el-input style="width:50%;" v-model="videoChatPrice" type="number" placeholder="请输入视频聊天收费"></el-input>
				</div>

				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">兴趣爱好：</span>
					<el-input style="width:50%;" v-model="hobbiesInterests" type="textarea" :rows="3"
						placeholder="请输入兴趣爱好"></el-input>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">自我介绍：</span>
					<el-input style="width:50%;" v-model="introduceYourself" type="textarea" :rows="3"
						placeholder="请输入自我介绍"></el-input>
				</div>
				<div style="margin-bottom: 10px;display: flex;align-items: center;">
					<span style="width: 200px;display: inline-block;text-align: right;">个人形象：</span>
					<div style="display: flex;flex-wrap: wrap;">
						<div class="imgs" v-for="(item,index) in userImg" :key="index">
							<img width="100%" class="images" height="100%" :src="item" alt="">
							<span class="dels">
								<i class="el-icon-delete" @click="clear1(index)"></i>
							</span>
						</div>
						<div class="imgs">
							<!-- adornUrlUpImg -->
							<!-- $http.adornUrl('alioss/upload') -->
							<el-upload :action="$http.adornUrlUpImg('alioss/upload')" list-type="picture-card"
								:show-file-list="false" :on-success="handleUploadSuccess3" :on-progress="onprogress1">
								<el-progress v-if="percentage1>0 && percentage1<100" type="circle"
									:percentage="percentage1"></el-progress>
								<i v-else class="el-icon-plus"></i>
							</el-upload>
						</div>
					</div>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">所在地：</span>
					<el-cascader style="width:50%" size="large" :options="options" ref="cascaderAddr1" v-model="storeAddress"
					  :placeholder="storeAddre" @change="handleChange1" :value="storeAddre">
					</el-cascader>
				</div>
				<!-- <div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">纬度：</span>
					<el-input v-model="latitude" style="width:50%;" placeholder="请输入纬度" disabled></el-input>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">经度：</span>
					<el-input v-model="longitude" style="width:50%;" placeholder="请输入经度" disabled></el-input>
				</div>
				<div>
					<div id="container1" style="width:80%;height:500px;margin-left: 10%;"></div>
				</div> -->
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisibleR = false">取 消</el-button>
					<el-button type="primary" @click="refusetoUp()">确 定</el-button>
				</div>
			</el-dialog>
			<!-- 用户列表 -->
			<el-dialog title="用户列表" :visible.sync="dialogFormVisible3" center width="70%">
				<div style="margin:2% 0;display: inline-block;">
					<el-input style="width: 150px;" @keydown.enter.native="userclick" clearable placeholder="请输入手机号"
						v-model="phone1"></el-input>&nbsp;&nbsp;&nbsp;&nbsp;
					<el-input style="width: 150px;" @keydown.enter.native="userclick" clearable placeholder="请输入昵称"
						v-model="nickName2"></el-input>
					<el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="userclick">
						查询
					</el-button>
					<el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="userclose">
						重置
					</el-button>
				</div>
				<el-table width="780px" v-loading="tableDataLoading4" :data="userIds.list">
					<el-table-column prop="userId" width="80" label="编号">
					</el-table-column>
					<el-table-column prop="userName"  label="昵称">
						<template slot-scope="scope">
							<span style="color: #f56c6c;">{{scope.row.userName ? scope.row.userName : '未设置'}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="phone" label="手机号">
						<template slot-scope="scope">
							<span>{{scope.row.phone ? scope.row.phone : '未绑定'}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="createTime" width="160" label="创建时间">
					</el-table-column>
					<el-table-column label="操作" fixed='right' width="120">
						<template slot-scope="scope">
							<el-button size="mini" type="primary" @click="confirm(scope.row)">确定
							</el-button>
						</template>
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChange2" @current-change="handleCurrentChange2"
						:page-sizes="[5, 10, 15, 20]" :page-size="limitU" :current-page="pageU"
						layout="total,sizes, prev, pager, next,jumper" :total="userIds.totalCount">
					</el-pagination>
				</div>
			</el-dialog>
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
	import {
		jsonp
	} from 'vue-jsonp'
	var geocoder, map, markersArray = [];
	export default {
		data() {
			return {
				limit: 10,
				page: 1,
				dataTitleT: '',
				starSignT: '',
				userNameT: '',
				phoneT: '',
				educationT: '',
				incomeT: '',
				corporateNameT: '',
				careerT: '',
				content: '',
				status: '',
				statusT:'',
				cityT: '',
				startTime: '',
				endTime: '',
				screen: 1,
				statesnum2: [{
						value: 1,
						label: '发布时间'
					},
					{
						value: 2,
						label: '浏览次数'
					}
				],
				statesnum: [{
						value: '',
						label: '全部'
					},
					// {
					// 	value: 0,
					// 	label: '--'
					// },
					{
						value: 1,
						label: '待审核'
					},
					{
						value: 2,
						label: '已通过'
					},
					{
						value: 3,
						label: '已拒绝'
					},

					// {	value: 3,
					// 	label: '已拒绝'
					// }, {
					// 	value: 4,
					// 	label: '已封禁'
					// }
				],
				IsShowT: '',
				statesnumz: [{
						value: '',
						label: '全部'
					},

					{
						value: 1,
						label: '是'
					},
					{
						value: 0,
						label: '否'
					},
				],
				vehicleT: '',
				hasHouseT: '',
				marriageStatusT: '',
				minAge: '',
				maxAge: '',
				sexT: '',
				marriageStatusnum: [{
					value: '',
					label: '全部'
				}, {
					value: 1,
					label: '未婚'
				}, {
					value: 2,
					label: '离异'
				}, {
					value: 3,
					label: '已婚'
				}, {
					value: 4,
					label: '丧偶'
				}],

				hasHousenum: [{
					value: '',
					label: '全部'
				}, {
					value: 1,
					label: '有'
				}, {
					value: 0,
					label: '无'
				}],
				sexum: [{
					value: '',
					label: '全部'
				}, {
					value: 1,
					label: '男'
				}, {
					value: 2,
					label: '女'
				}],

				classIdT: '',
				classList: [{
					classId: '',
					className: '全部'
				}],

				userName: '',
				activeName: 'first',
				tableDataLoading: false,
				dialogFormVisible: false,
				tableData: {},
				checkBoxData: [], //多选框选择的值
				activeName: 'first',
				openValue: 1,
				closeValue: 0,
				// 添加、修改
				classListA: [],
				titles: '添加服务',
				dialogFormVisibleR: false,
				realName: '', //真实姓名
				userImg: [], //个人形象
				userIssueId: '',
				userId: '', //用户id
				sex: '', //性别 1男 2女
				age: '', //年龄
				birthday: "", //生日
				starSign: '', //星座
				userHeight: '', //身高
				userWeight: '', //体重
				address: '', //地址
				expectation: "", //我期望
				refuse: "", //我拒绝
				peopleNum:'',
				day:'',
				topDay:'',


				dataStatus: '', //资料状态 0下架 1正常
				fraction: '', //权重分数
				lng: '', //经度
				lat: '', //纬度
				longitude: '', //维度
				latitude: '', //经度


				classId: '', //分类id
				phone: '', //联系方式
				label: [], //标签
				province: '', //省
				city: '', //市
				county: '', //县
				percentage1: 0,
				storeAddress: [],
				storeAddressJx: [],
				storeAddre: '请选择城市',
				storeAddreJx: '请选择城市',
				options: regionData,
				bq: '',
				dialogFormVisible3: false,
				tableDataLoading4: false,
				phone1: '',
				nickName2: '',
				limitU: 10,
				pageU: 1,
				userIds: {},
				nickName1: '',
				userIdss: '',

				banRemark: '',
				shopId: '',
				types: 1,
				
				isVideoChat:1,
				videoChatPrice:'',
				isVoiceChat:1,
				voiceChatPrice:'',
				maritalStatus:1,
				isHouse:1,
				isCar:1,
				isBeautiful:1,
				
				isPreference:1,
				xueliList: [], //学历
				xinziList: [], //薪资
				qualification:'',
				occupation:'',
				corporation:'',
				monthlyIncome:'',
				hobbiesInterests:'',
				introduceYourself:'',
				homeTownProvince:'',
				homeTownCity:'',
				homeTownDistricts:'',
				addressProvince:'',
				addressCity:'',
				addressDistricts:'',
				yuyinMin:0,
				yuyinMax:0,
				shipinMin:0,
				shipinMax:0,
				
				
				


			}
		},
		methods: {
			change( item) {
				this.$http({
					url: this.$http.adornUrl('userIssue/updateUserIssue'),
					method: 'post',
					// params: this.$http.adornParams({
					data: this.$http.adornData({
						'userIssueId': item.userIssueId,
						'isRecommend': item.isRecommend,
						'isVoiceChat': item.isVoiceChat,
						'isVideoChat': item.isVideoChat,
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
							type: 'error',
							duration: 1500,
							onClose: () => {
								this.dataSelect()
							}
						})
					}

				})
			},
			handleClick(tab, event) {
				if (tab._props.label === '资料列表') {
					this.page = 1
					this.limit = 10
					this.statusT = ''
					this.dataSelect()
				}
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
			handleSizeChange2(val) {
				this.limitU = val
				this.userClass()
			},
			handleCurrentChange2(val) {
				this.pageU = val
				this.userClass()
			},
			handleSizeChange3(val) {
				this.limitU = val
				this.baoguangzhiClass()
			},
			handleCurrentChange3(val) {
				this.pageU = val
				this.baoguangzhiClass()
			},
			//单条任务通过
			passClicks(row) {
				this.status = 1
				this.content = '同意'
				this.$http({
					url: this.$http.adornUrl('userIssue/updateUserIssue'),
					method: 'post',
					data: this.$http.adornData({
						'status': this.status,
						'userIssueId': row.userIssueId,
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
							type: 'error',
							duration: 1500,
							onClose: () => {
								this.dataSelect()
							}
						})
					}
				})
			},
			//审核拒绝
			refuseClick(rows) {
				this.status = 2
				this.userIssueId = rows.userIssueId
				this.content = ''
				this.isVoiceChat = rows.isVoiceChat
				this.isVideoChat = rows.isVideoChat
				this.voiceChatPrice = rows.voiceChatPrice
				this.videoChatPrice = rows.videoChatPrice
				this.dialogFormVisible = true
			},
			refuseto() {
				if(this.status == 2){
					if(this.isVoiceChat ==1){
						if (this.voiceChatPrice === ''||this.voiceChatPrice ==null) {
							this.$notify({
								title: '提示',
								duration: 1800,
								message: '请输入语音聊天收费',
								type: 'warning'
							})
							return
						}
						if(Number(this.voiceChatPrice)<Number(this.yuyinMin)  || Number(this.voiceChatPrice)>Number(this.yuyinMax) ){
							this.$notify({
								title: '提示',
								duration: 1800,
								message: '语音聊天收费收费区间为：'+this.yuyinMin+'-'+this.yuyinMax,
								type: 'warning'
							})
							return
						}
						
					}
					
					if(this.isVideoChat ==1){
						if (this.videoChatPrice === ''||this.videoChatPrice ==null) {
							this.$notify({
								title: '提示',
								duration: 1800,
								message: '请输入视频聊天收费',
								type: 'warning'
							})
							return
						}
						if(Number(this.videoChatPrice)<Number(this.shipinMin)  || Number(this.videoChatPrice)>Number(this.shipinMax) ){
							this.$notify({
								title: '提示',
								duration: 1800,
								message: '视频聊天收费收费区间为：'+this.shipinMin+'-'+this.shipinMax,
								type: 'warning'
							})
							return
						}
					}
				}else{
					if (this.content == '') {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '请输入审核理由',
							type: 'warning'
						})
						return
					}
				}
				
				this.$http({
					url: this.$http.adornUrl('userIssue/updateUserIssue'),
					method: 'post',
					data: this.$http.adornData({
						'status': this.status,
						'userIssueId': this.userIssueId,
						'auditContent': this.content,
						'voiceChatPrice':this.voiceChatPrice,
						'videoChatPrice':this.videoChatPrice,
					})
				}).then(({
					data
				}) => {
					if(data.code==0){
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
			},
			// 查询
			select() {
				this.page = 1
				this.limit = 10
				this.dataSelect()
			}, // 查询
			select1() {
				this.page = 1
				this.limit = 10
				this.dataSelect()
			},
			// 重置
			cleans() {
				this.statusT = ''
				this.dataTitleT = ''
				this.cityT = ''
				this.vehicleT = ''
				this.hasHouseT = ''
				this.sexT = ''
				this.minAge = ''
				this.maxAge = ''

				this.marriageStatusT = ''
				this.screen = 1
				this.starSignT = ''
				this.educationT = ''
				this.incomeT = ''
				this.corporateNameT = ''
				this.careerT = ''
			
				this.IsShowT = ''

				this.dataSelect()
			},
			//获取分类列表
			getClassList() {
				this.$http({
					url: this.$http.adornUrl('admin/scTableClass/getClassList'),
					method: 'get',
					params: this.$http.adornParams({
						'className': '',
						'isEnable': 1
					})
				}).then(({
					data
				}) => {
					let returnData = data.data.records
					this.classList = [...this.classList, ...returnData]
					this.classListA = data.data.records
				})
			},
			// 获取数据列表
			dataSelect() {
				if (this.minAge != '' || this.maxAge != '') {
					if (this.minAge === '') {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '最小年龄不能为空',
							type: 'warning'
						})
						return
					}
					if (this.maxAge === '') {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '最大年龄不能为空',
							type: 'warning'
						})
						return
					}
				}
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('userIssue/selectUserIssueList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'userName': this.dataTitleT,
						'status': this.statusT,
						'phone': '',
						'city': this.cityT,
						'address': this.vehicleT,
						'hasHouse': this.hasHouseT,
						'marriageStatus': this.marriageStatusT,
						'sex': this.sexT,
						'minAge': this.minAge,
						'maxAge': this.maxAge,
						'minDistance': this.starSignT,
						'maxDistance': this.educationT,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.tableData = returnData
				})
			},

			// 是否推荐
			changeTj(val, row) {
				this.$http({
					url: this.$http.adornUrl('admin/userData/saveUserData'),
					method: 'post',
					data: this.$http.adornData({

						// 'dataStatus': row.dataStatus,
						'userImg': row.userImg,
						'realName': row.realName,
						'userIssueId': row.userIssueId,
						'userId': row.userId,
						'sex': row.sex,
						'age': row.age,
						'birthday': row.birthday,
						'starSign': row.starSign,
						'userHeight': row.userHeight,
						'userWeight': row.userWeight,
						'education': row.education,
						'career': row.career,
						'corporateName': row.corporateName,
						'homeProvince': row.homeProvince,
						'homeCity': row.homeCity,
						'homeCounty': row.homeCounty,
						'locationProvince': row.locationProvince,
						'locationCity': row.locationCity,
						'locationCounty': row.locationCounty,
						'income': row.income,
						'marriageStatus': row.marriageStatus,
						'hasHouse': row.hasHouse,
						'vehicle': row.vehicle,
						'interest': row.interest,
						'feelingAngle': row.feelingAngle,
						'myIntro': row.myIntro,
						'idealAspect': row.idealAspect,
						'wxNumber': row.wxNumber,
						'dataStatus': row.dataStatus,
						'fraction': row.fraction,
						'lng': row.lng,
						'lat': row.lat,
						'peopleNum': row.peopleNum,
						'day': row.day,
						'topDay': row.topDay,
						
						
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
							onClose: () => {
								this.dataSelect()
							}
						})
					}
				})
			},
			// 是否展示
			changeZs(val, row) {
				this.$http({
					url: this.$http.adornUrl('admin/userData/saveUserData'),
					method: 'post',
					data: this.$http.adornData({

						// 'dataStatus': row.dataStatus,
						'userImg': row.userImg,
						'realName': row.realName,
						'userIssueId': row.userIssueId,
						'userId': row.userId,
						'sex': row.sex,
						'age': row.age,
						'birthday': row.birthday,
						'starSign': row.starSign,
						'userHeight': row.userHeight,
						'userWeight': row.userWeight,
						'education': row.education,
						'career': row.career,
						'corporateName': row.corporateName,
						'homeProvince': row.homeProvince,
						'homeCity': row.homeCity,
						'homeCounty': row.homeCounty,
						'locationProvince': row.locationProvince,
						'locationCity': row.locationCity,
						'locationCounty': row.locationCounty,
						'income': row.income,
						'marriageStatus': row.marriageStatus,
						'hasHouse': row.hasHouse,
						'vehicle': row.vehicle,
						'interest': row.interest,
						'feelingAngle': row.feelingAngle,
						'myIntro': row.myIntro,
						'idealAspect': row.idealAspect,
						'wxNumber': row.wxNumber,
						'dataStatus': row.dataStatus,
						'fraction': row.fraction,
						'lng': row.lng,
						'lat': row.lat,
						'isShow': row.isShow,
						'peopleNum': row.peopleNum,
						'day': row.day,
						'topDay': row.topDay,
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
							onClose: () => {
								this.dataSelect()
							}
						})
					}
				})
			},
			// 添加、修改 服务
			addBtn(row) {
				// console.log('row.corporation',row.corporation)
				if (row) {
					
					this.titles = '修改资料'
					this.realName = row.userName //真实姓名
					this.userIssueId = row.userIssueId
					this.userId = row.userId //用户id
					this.sex = row.sex //性别 1男 2女
					// this.age = row.age //年龄
					this.birthday = row.birthday //生日
					this.userHeight = row.height //身高
					this.userWeight = row.weight //体重
					this.address = row.address //地址
					
					this.expectation = row.expectation //我期望
					this.refuse = row.refuse //我拒绝
					this.dataStatus = row.dataStatus //资料状态 0下架 1正常
					this.qualification =  row.qualification
					this.occupation =  row.occupation
					this.corporation =  row.corporation
					this.monthlyIncome =  row.monthlyIncome
					this.hobbiesInterests =  row.hobbiesInterests
					this.introduceYourself =  row.introduceYourself
					this.homeTownProvince = row.homeTownProvince
					this.homeTownCity = row.homeTownCity
					this.homeTownDistricts = row.homeTownDistricts
					this.addressProvince = row.addressProvince
					this.addressCity = row.addressCity
					this.addressDistricts = row.addressDistricts
					this.storeAddress = []
					this.storeAddressJx = []
					this.storeAddre = this.addressProvince + '/' + this.addressCity + '/' + this.addressDistricts
					this.storeAddreJx = this.homeTownProvince + '/' + this.homeTownCity + '/' + this.homeTownDistricts
					this.peopleNum = row.peopleNum
					this.day = row.day
					this.topDay =row.topDay
					this.userIdss = row.userId
					this.nickName1 = row.userName
					if (row.longitude) {
						this.longitude = row.longitude //维度
					} else {
						this.longitude = ''
					}
					if (row.latitude) {
						this.latitude = row.latitude //经度
					} else {
						this.latitude = ''
					}
					
					if (row.userImages) {
						this.userImg = row.userImages.split(',')
					} else {
						this.userImg = []
					}
					
					if(row.isVideoChat!=null){
						this.isVideoChat = row.isVideoChat
					}else{
						this.isVideoChat = 1 
					}
					
					this.videoChatPrice = row.videoChatPrice
					if(row.isVoiceChat!=null){
						this.isVoiceChat = row.isVoiceChat
					}else{
						this.isVoiceChat = 1 
					}
					this.voiceChatPrice = row.voiceChatPrice
					if(row.isBeautiful!=null){
						this.isBeautiful =  row.isBeautiful
					}else{
						this.isBeautiful = 1 
					}
					if(row.isPreference!=null){
						this.isPreference = row.isPreference
					}else{
						this.isPreference = 1 
					}
					
					if(row.maritalStatus!=null){
						this.maritalStatus = Number(row.maritalStatus)
					}else{
						this.maritalStatus = 1 
					}
					if(row.isHouse!=null){
						this.isHouse = Number(row.isHouse)
					}else{
						this.isHouse = 1 
					}
					if(row.isCar!=null){
						this.isCar = Number(row.isCar)
					}else{
						this.isCar = 1 
					}
					
					
				} else {
					this.titles = '添加资料'
					this.realName = '' //真实姓名
					this.userImg = [] //个人形象
					this.userIssueId = ''
					this.userId = '' //用户id
					this.sex = '' //性别 1男 2女
					this.age = '' //年龄
					this.birthday = '' //生日
					this.starSign = ''
					this.userHeight = '' //身高
					this.userWeight = '' //体重
					this.expectation = '' //我期望
					this.refuse = '' //我拒绝
					this.address = '请选择城市' //所在地
					this.dataStatus = '' //资料状态 0下架 1正常
					this.longitude = '' //维度
					this.latitude = '' //经度
					this.userIdss = ''
					this.nickName1 = ''
					this.peopleNum = ''
					this.day = ''
					this.topDay = ''
					
					this.isVideoChat = 1
					this.videoChatPrice = ''
					this.isVoiceChat = 1
					this.voiceChatPrice = ''
					this.isBeautiful = 1
					this.isPreference = 1
					
					this.maritalStatus = 1
					this.isHouse = 1
					this.isCar = 1
					
					this.qualification = ''
					this.occupation = ''
					this.corporation = ''
					this.monthlyIncome = ''
					this.hobbiesInterests = ''
					this.introduceYourself = ''
					this.homeTownProvince = ''
					this.homeTownCity = ''
					this.homeTownDistricts = ''
					this.addressProvince = ''
					this.addressCity = ''
					this.addressDistricts = ''
					this.storeAddress = []
					this.storeAddressJx = []
					this.storeAddre = '请选择所在地'
					this.storeAddreJx ='请选择家乡'
					
				}
				// this.getMyLocation();
				this.dialogFormVisibleR = true
			},
			// 确认 添加、修改
			refusetoUp() {
				if (this.userIdss == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请选择发布人',
						type: 'warning'
					})
					return
				}
				if (this.sex === '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请选择性别',
						type: 'warning'
					})
					return
				}

				if (this.birthday === '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请选择生日',
						type: 'warning'
					})
					return
				}
				if (Number(this.userHeight) === '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入身高',
						type: 'warning'
					})
					return
				}
				if (Number(this.userWeight) === '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入体重',
						type: 'warning'
					})
					return
				}
				if (this.qualification=='' ) {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '学历不能为空',
						type: 'warning'
					})
					return
				}
				if (this.monthlyIncome == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '月收入不能为空',
						type: 'warning'
					})
					return
				}
				if (this.homeTownProvince == '' ) {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '家乡不能为空',
						type: 'warning'
					})
					return
				}
				if (this.isVoiceChat === 0&&this.isVideoChat===0) {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '语音聊天和视频聊天不能同时关闭',
						type: 'warning'
					})
					return
				}
				if(this.isVoiceChat === 1){
					if (this.voiceChatPrice === '') {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '语音聊天收费不能为空',
							type: 'warning'
						})
						return
					}
					if (Number(this.voiceChatPrice) === 0) {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '语音聊天收费不能为0',
							type: 'warning'
						})
						return
					}
				}
				if(this.isVideoChat === 1){
					if (Number(this.videoChatPrice) === 0) {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '视频聊天收费不能为0',
							type: 'warning'
						})
						return
					}
					if (this.videoChatPrice === '') {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '视频聊天收费不能为空',
							type: 'warning'
						})
						return
					}
				}
				if (this.hobbiesInterests == '' ) {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '兴趣爱好不能为空',
						type: 'warning'
					})
					return
				}
				if (this.introduceYourself == '' ) {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '自我介绍不能为空',
						type: 'warning'
					})
					return
				}
				if (this.addressProvince == '' ) {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '所在地不能为空',
						type: 'warning'
					})
					return
				}
				if (this.userImg.length == 0) {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请上传个人形象图',
						type: 'warning'
					})
					return
				}
				if (this.userIssueId) {
					this.$http({
						url: this.$http.adornUrl('userIssue/updateUserIssue'),
						method: 'post',
						data: this.$http.adornData({
							// params: this.$http.adornParams({
							'userImages': this.userImg.toString(),
							'userName': this.realName,
							'userIssueId': this.userIssueId,
							'userId': this.userIdss,
							'sex': this.sex,
							'birthday': this.birthday,
							'height': this.userHeight,
							'weight': this.userWeight,
							'expectation': this.expectation,
							'refuse': this.refuse,
							'address': this.address,
							'dataStatus': this.dataStatus,
							'longitude': this.longitude,
							'latitude': this.latitude,
							'peopleNum': this.peopleNum,
							'day': this.day,
							'topDay': this.topDay,
							'isVideoChat': this.isVideoChat,
							'videoChatPrice': this.videoChatPrice,
							'isVoiceChat': this.isVoiceChat,
							'voiceChatPrice': this.voiceChatPrice,
							'isBeautiful': this.isBeautiful,
							'isPreference': this.isPreference,
							'qualification': this.qualification,
							'occupation': this.occupation,
							'corporation': this.corporation,
							'monthlyIncome': this.monthlyIncome,
							'hobbiesInterests': this.hobbiesInterests,
							'introduceYourself': this.introduceYourself,
							'homeTownProvince': this.homeTownProvince,
							'homeTownCity': this.homeTownCity,
							'homeTownDistricts': this.homeTownDistricts,
							'addressProvince': this.addressProvince,
							'addressCity': this.addressCity,
							'addressDistricts': this.addressDistricts,
							'maritalStatus': this.maritalStatus,
							'isHouse': this.isHouse,
							'isCar': this.isCar,
						
						})
					}).then(({
						data
					}) => {
						if (data.code === 0) {
							this.$message({
								type: 'success',
								message: '操作成功'
							})
							this.dataSelect()
							this.dialogFormVisibleR = false
						} else {
							this.$message({
								type: 'error',
								message: data.msg
							})
						}
					});
				} else {

					this.$http({
						url: this.$http.adornUrl('userIssue/insertUserIssue'),
						method: 'post',
						data: this.$http.adornData({
							'userImages': this.userImg.toString(),
							'userName': this.realName,
							'userIssueId': this.userIssueId,
							'userId': this.userIdss,
							'sex': this.sex,
							'birthday': this.birthday,
							'height': this.userHeight,
							'weight': this.userWeight,
							'expectation': this.expectation,
							'refuse': this.refuse,
							'address': this.address,
							'dataStatus': this.dataStatus,
							'longitude': this.longitude,
							'latitude': this.latitude,
							'peopleNum': this.peopleNum,
							'day': this.day,
							'topDay': this.topDay,
							'isVideoChat': this.isVideoChat,
							'videoChatPrice': this.videoChatPrice,
							'isVoiceChat': this.isVoiceChat,
							'voiceChatPrice': this.voiceChatPrice,
							'isBeautiful': this.isBeautiful,
							'isPreference': this.isPreference,
							'qualification': this.qualification,
							'occupation': this.occupation,
							'corporation': this.corporation,
							'monthlyIncome': this.monthlyIncome,
							'hobbiesInterests': this.hobbiesInterests,
							'introduceYourself': this.introduceYourself,
							'homeTownProvince': this.homeTownProvince,
							'homeTownCity': this.homeTownCity,
							'homeTownDistricts': this.homeTownDistricts,
							'addressProvince': this.addressProvince,
							'addressCity': this.addressCity,
							'addressDistricts': this.addressDistricts,
							'maritalStatus': this.maritalStatus,
							'isHouse': this.isHouse,
							'isCar': this.isCar,
							
						})
					}).then(({
						data
					}) => {
						if (data.code === 0) {
							this.$message({
								type: 'success',
								message: '操作成功'
							})
							this.dataSelect()
							this.dialogFormVisibleR = false
						} else {
							this.$message({
								type: 'error',
								message: data.msg
							})
						}
					});
				}

			},

			//上传个人形象
			handleUploadSuccess3(file, fileList) {
				this.userImg.push(file.data)
				console.log('this.contentImg', this.userImg)
			},
			onprogress1(event, file, fileList) {
				this.percentage1 = parseInt(event.percent)
			},
			// 删除个人形象
			clear1(index) {
				this.userImg.splice(index, 1);
			},

			// 获取用户列表弹框
			userselect() {
				this.dialogFormVisible3 = true
				this.pageU = 1
				this.nickName2 = ''
				this.phone1 = ''
				this.userClass()
			},
			// 获取用户列表
			userClass() {

				this.tableDataLoading4 = true
				this.$http({
					url: this.$http.adornUrl('user/selectUserList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.pageU,
						'limit': this.limitU,
						'isVip': '',
						'userName': this.nickName2,
						'phone': this.phone1,
						'platform': '',
						'userType': '',
						'inviterCode': '',
						'isNotUserIssue':1
					})

				}).then(({
					data
				}) => {
					this.tableDataLoading4 = false
					let returnData = data.data
					this.userIds = returnData
				})
			},
			// 查询用户列表
			userclick() {
				this.pageU = 1
				this.tableDataLoading4 = true
				this.userClass()
			},
			// 重置用户列表数据
			userclose() {
				this.pageU = 1
				this.phone1 = ''
				this.nickName2 = ''
				this.tableDataLoading4 = true
				this.userClass()
			},
			// 确定用户
			confirm(row) {
				this.userIdss = row.userId
				this.nickName1 = row.userName
				this.phone = row.phone
				this.realName = row.userName
				this.sex = row.sex
				this.birthday = row.birthday
				this.userHeight = row.height
				this.userWeight = row.weight

				this.dialogFormVisible3 = false
			},

			// 解封服务
			updateBansJ(row) {
				this.$confirm('确定解禁该服务吗？', '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('admin/ScTableData/banData'),
						method: 'post',
						params: this.$http.adornParams({
							'userIssueId': row.userIssueId,
							'refuseReason': '解禁服务'
						})
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.$message({
								message: '操作成功',
								type: 'success'
							});
							this.dataSelect()
						} else {
							this.$message.error(data.msg);
						}
					})
				}).catch(() => {
					this.$message({
						type: 'info',
						message: '已取消'
					});
				});
			},
			dataSelect1() {
				if (this.$route.query.status) {
					this.statusT = Number(this.$route.query.status)
				} else {
					this.statusT = ''
				}
				this.dataSelect()
				this.xianshi()
			},
			// 删除
			deleteBtn(row) {
				this.$confirm('确定删除该信息吗？', '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('/userIssue/deleteUserIssue'),
						method: 'post',
						params: this.$http.adornParams({
							'userIssueId': row.userIssueId
						})
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.$message({
								message: '操作成功',
								type: 'success'
							});
							this.dataSelect()
						} else {
							this.$message.error(data.msg);
						}
					})
				}).catch(() => {
					that.$message({
						type: 'info',
						message: '已取消'
					});
				});
			},
			//定位获得当前位置信息
			getMyLocation() {
				if (this.longitude == '' || this.latitude == '') {
					let data = {
						key: "ZBABZ-ZWECU-UQTVV-4LYDR-COK3F-5SF75", //申请的密钥
						output: "jsonp",
					};
					let url = "https://apis.map.qq.com/ws/location/v1/ip"
					this.$jsonp(url, data).then(res => {
						console.log('获取Ip定位成功----', res.result)
						// this.longitude = res.result.location.lng
						// this.latitude = res.result.location.lat
						// this.province = res.result.ad_info.province
						// this.city = res.result.ad_info.city
						// this.district = res.result.ad_info.district
						this.address = res.result.ad_info.city

					}).catch(err => {
						this.$toast('获取Ip定位失败--', err.message)
					})
				}

				// this.setMap();
				var geolocation = new qq.maps.Geolocation("ZBABZ-ZWECU-UQTVV-4LYDR-COK3F-5SF75", "来点小收入");
				geolocation.getIpLocation(this.showPosition, this.showErr);
			},
			showPosition(position) {
				console.log(position);
				// this.latitude = position.lat;
				// this.longitude = position.lng;
				// this.city = position.city;
				this.setMap();
			},
			showErr(e) {
				console.log("定位失败", e);
				this.getMyLocation(); //定位失败再请求定位，测试使用
			},
			//位置信息在地图上展示
			setMap() {
				//步骤：定义map变量 调用 qq.maps.Map() 构造函数   获取地图显示容器
				//设置地图中心点
				var myLatlng = new qq.maps.LatLng(this.latitude, this.longitude);
				//定义工厂模式函数
				var myOptions = {
					zoom: 13, //设置地图缩放级别
					center: myLatlng, //设置中心点样式
					mapTypeId: qq.maps.MapTypeId.ROADMAP //设置地图样式详情参见MapType
				}
				// //获取dom元素添加地图信息
				var map = new qq.maps.Map(document.getElementById("container1"), myOptions);
				//给地图添加点击事件

				//给定位的位置添加图片标注
				var marker = new qq.maps.Marker({
					position: myLatlng,
					map: map
				});
				// `````````````
				var that = this;
				if (that.longitude == '') {
					var center = new qq.maps.LatLng(34.34281541842994, 108.93970884382725);
				} else {
					var center = new qq.maps.LatLng(that.latitude, that.longitude);
				}

				var map = new qq.maps.Map(document.getElementById("container1"), {
					center: center,
					zoom: 13
				});
				var marker = new qq.maps.Marker({
					position: center,
					map: map
				});
				var latlngBounds = new qq.maps.LatLngBounds();
				qq.maps.event.addListener(map, "click", function(event) {
					console.log(event, qq.maps);
					that.longitude = event.latLng.getLng(); // 经度
					that.latitude = event.latLng.getLat(); // 纬度
					jsonp('https://apis.map.qq.com/ws/geocoder/v1/?location=' + event.latLng.getLat() + ',' + event
						.latLng
						.getLng() + '&key=ZBABZ-ZWECU-UQTVV-4LYDR-COK3F-5SF75&get_poi=1&output=jsonp', {
							myCustomUrlParam: 'veryNice'
						}).then(response => {
						console.log('response', response, response.result.address_component.city)
						// that.detailedAddress = response.result.formatted_addresses.recommend
						that.address = response.result.address_component.city
						console.log('response666666666', that.address)
					}).catch(error => {
						// handle error
					}).then(() => {
						// always executed
					});
					if (markersArray) {
						for (let i in markersArray) {
							markersArray[i].setMap(null);
						}
					}
					var marker = new qq.maps.Marker({
						map: map,
						position: event.latLng
					});
					markersArray.push(marker);

				});
				geocoder = new qq.maps.Geocoder({
					complete: function(result) {
						console.log(result);
						that.longitude = result.detail.location.lng;
						that.latitude = result.detail.location.lat;
						map.setCenter(result.detail.location);
						var marker = new qq.maps.Marker({
							map: map,
							position: result.detail.location
						});
						markersArray.push(marker);
					}
				});
			},
			// 地图定位
			phoneSelect() {
				console.log(this.address)
				// this.address = this.province+ this.city+this.district+this.address
				var addr = this.province + this.city + this.district + this.address
				let that = this
				jsonp('https://apis.map.qq.com/ws/geocoder/v1/?address==' + addr +
					'&key=ZBABZ-ZWECU-UQTVV-4LYDR-COK3F-5SF75&get_poi=1&output=jsonp', {
						myCustomUrlParam: 'veryNice'
					}).then(response => {
					// handle success
					console.log('response', response)
					that.longitude = response.result.location.lng; // 经度
					that.latitude = response.result.location.lat; // 纬度
					// that.address = response.result.title
					that.setMap()
				}).catch(error => {
					// handle error
				}).then(() => {
					// always executed
				});
			},

			baoguangzhiClass() {
				this.tableDataLoading4 = true
				this.$http({
					url: this.$http.adornUrl('admin/fractionDetail/getFractionDetailList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.pageU,
						'limit': this.limitU,
						'userId': this.userIdss,
						'type': '',
						'classify': this.classify,
					})

				}).then(({
					data
				}) => {
					this.tableDataLoading4 = false
					let returnData = data.data
					this.userIds = returnData
				})
			},
			// 查询用户列表
			userclickB() {
				this.pageU = 1
				this.baoguangzhiClass()
			},
			// 重置用户列表数据
			usercloseB() {
				this.pageU = 1
				this.classify = ''
				this.baoguangzhiClass()
			},
			// 导出
			exportBtn() {

				this.$http({
					url: this.$http.adornUrl('admin/userData/exportExcel'),
					method: 'get',
					responseType: 'blob',
					params: this.$http.adornParams({
						// 'page': page,
						// 'size': this.size,
						'realName': this.dataTitleT,
						'dataStatus': this.statusT,
						'province': '',
						'locationCity': this.cityT,
						'county': '',
						'vehicle': this.vehicleT,
						'hasHouse': this.hasHouseT,
						'marriageStatus': this.marriageStatusT,
						'sex': this.sexT,
						'minAge': this.minAge,
						'maxAge': this.maxAge,
						'starSign': this.starSignT,
						'education': this.educationT,
						'income': this.incomeT,
						'corporateName': this.corporateNameT,
						'career': this.careerT,
						'startTime': this.startTime,
						'endTime': this.endTime,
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
						elink.download = '资料列表.xlsx'
						elink.style.display = 'none'
						elink.href = url
						document.body.appendChild(elink)
						elink.click()
						document.body.removeChild(elink)
					}
				})
			},
			// 获取 家乡 省市区
			handleChange(value) {
			  value = this.$refs['cascaderAddr'].currentLabels
			  this.homeTownProvince = value[0]
			  this.homeTownCity = value[1]
			  this.homeTownDistricts = value[2]
			  if (this.homeTownCity == '市辖区') {
			    this.homeTownCity = this.homeTownProvince
			  }
			},
			// 获取 所在地 省市区
			handleChange1(value) {
			  value = this.$refs['cascaderAddr1'].currentLabels
			  this.addressProvince = value[0]
			  this.addressCity = value[1]
			  this.addressDistricts = value[2]
			  if (this.addressCity == '市辖区') {
			    this.addressCity = this.addressProvince
			  }
			},
			// 获取配置
			xianshi() {
				
				//学历
			  this.$http({
			    url: this.$http.adornUrl('app/common/type/1049'),
			    method: 'get',
			    data: this.$http.adornData({})
			  }).then(({
			    data
			  }) => {
			    if (data.code == 0) {
			      if (data.data.value) {
			        this.xueliList = data.data.value.split(',')
			      } else {
			        this.xueliList = []
			      }
			    }
			  })
			  //薪资
			  this.$http({
			    url: this.$http.adornUrl('app/common/type/1050'),
			    method: 'get',
			    data: this.$http.adornData({})
			  }).then(({
			    data
			  }) => {
			    if (data.code == 0) {
			      if (data.data.value) {
			        this.xinziList = data.data.value.split(',')
			      } else {
			        this.xinziList = []
			      }
			    }
			  })
			  // 语音最低收费
			  this.$http({
			    url: this.$http.adornUrl('app/common/type/1053'),
			    method: 'get',
			    data: this.$http.adornData({})
			  }).then(({
			    data
			  }) => {
			    if (data.code == 0) {
			        this.yuyinMin = data.data.value
			    }
			  })
			  // 语音最高收费
			  this.$http({
			    url: this.$http.adornUrl('app/common/type/1054'),
			    method: 'get',
			    data: this.$http.adornData({})
			  }).then(({
			    data
			  }) => {
			    if (data.code == 0) {
			        this.yuyinMax = data.data.value
			    }
			  })
			  // 视频最低收费
			  this.$http({
			    url: this.$http.adornUrl('app/common/type/1055'),
			    method: 'get',
			    data: this.$http.adornData({})
			  }).then(({
			    data
			  }) => {
			    if (data.code == 0) {
			        this.shipinMin = data.data.value
			    }
			  })
			  // 视频最高收费
			  this.$http({
			    url: this.$http.adornUrl('app/common/type/1056'),
			    method: 'get',
			    data: this.$http.adornData({})
			  }).then(({
			    data
			  }) => {
			    if (data.code == 0) {
			        this.shipinMax = data.data.value
			    }
			  })
			},
		},
		mounted() {
			if (this.$route.query.status) {
				this.statusT = Number(this.$route.query.status)
			} else {
				this.statusT = ''
			}
			//资料列表

			this.dataSelect()
			this.xianshi()


		},
		watch: {
			'$route': 'dataSelect1'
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

	.nf-filter-input--age {
		width: 120px;
	}

	.nf-filter-select {
		width: 150px;
	}

	.nf-filter-sep {
		margin: 0 6px;
		color: var(--nf-text-secondary, #909399);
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