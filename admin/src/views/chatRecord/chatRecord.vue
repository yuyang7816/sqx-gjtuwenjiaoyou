<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">聊天管理</span>
			<h2 class="nf-page-hero__title">聊天会话</h2>
			<p class="nf-page-hero__desc">查看用户聊天会话列表，支持按昵称筛选，可查看会话详细聊天内容与删除记录</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
				<el-form-item label="用户昵称">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入用户昵称"
						v-model="nickName">
					</el-input>
				</el-form-item>
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-search" @click="select">查询</el-button>
					<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans">重置</el-button>
				</el-form-item>
			</el-form>
		</div>

		<div class="nf-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData.list">
				<el-table-column fixed prop="chatConversationId" label="id" width="80">
				</el-table-column>
				<el-table-column prop="userName" label="用户昵称" width="150">
					<template slot-scope="scope">
						<div class="nf-link-name" @click="updates(scope.row.userId)">
							{{scope.row.userName ? scope.row.userName : '未绑定'}}
						</div>
						<div class="nf-link-name" @click="updates(scope.row.byUserId)">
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
								<img class="nf-avatar-thumb" :src="scope.row.avatar" alt="" slot="reference">
								<img class="nf-avatar-preview" :src="scope.row.avatar" alt="">
							</el-popover>
						</div>
						<div v-if="scope.row.byAvatar == null || scope.row.byAvatar == ''">
							暂无图片
						</div>
						<div v-else class="nf-avatar-row-gap">
							<el-popover placement="top-start" title="" trigger="hover">
								<img class="nf-avatar-thumb" :src="scope.row.byAvatar" alt="" slot="reference">
								<img class="nf-avatar-preview" :src="scope.row.byAvatar" alt="">
							</el-popover>
						</div>
					</template>
				</el-table-column>
				<el-table-column prop="content" label="最新聊天内容">
					<template slot-scope="scope">
						<div v-if="scope.row.messageType==1" v-html="scope.row.content"></div>
						<div v-if="scope.row.messageType==2">
							<el-popover placement="top-start" title="" trigger="hover">
								<img class="nf-avatar-thumb" :src="scope.row.content" alt="" slot="reference">
								<img class="nf-avatar-preview" :src="scope.row.content" alt="">
							</el-popover>
						</div>
						<div v-if="scope.row.messageType==3">
							<audio :src="scope.row.content" type="audio/wav" controls="controls"></audio>
						</div>
						<div v-if="scope.row.messageType==4">
							<el-popover placement="top-start" title="" trigger="hover">
								<img class="nf-avatar-thumb"
									:src="$http.adornUrl('emoji/'+scope.row.content)" alt=""
									slot="reference">
								<img class="nf-avatar-preview"
									:src="$http.adornUrl('emoji/'+scope.row.content)" alt="">
							</el-popover>
						</div>
						<div v-if="scope.row.messageType==6">
							<img class="nf-call-icon" src="../../assets/img/tonghua.png" alt="">语音通话
						</div>
						<div v-if="scope.row.messageType==5">
							<img class="nf-call-icon" src="../../assets/img/shipun.png" alt="">视频通话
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
				<el-table-column fixed='right' label="操作" width="150">
					<template slot-scope="scope">
						<el-button size="mini" type="primary" @click="complainDetails(scope.row)">聊天内容
						</el-button>
					</template>
				</el-table-column>
			</el-table>
			<div class="nf-pagination-wrap">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
					layout="total,sizes, prev, pager, next" :total="tableData.totalCount">
				</el-pagination>
			</div>
		</div>

		<!-- 聊天内容 -->
		<el-dialog title="聊天内容" :visible.sync="dialogFormVisible" center width="80%" custom-class="nf-chat-dialog">
			<div class="nf-filter-card nf-dialog-filter">
				<div class="nf-filter-card__head">
					<i class="el-icon-search"></i>
					<span>筛选条件</span>
				</div>
				<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select1">
					<el-form-item label="内容">
						<el-input class="nf-filter-input" @keydown.enter.native="select1" clearable placeholder="请输入聊天内容"
							v-model="content">
						</el-input>
					</el-form-item>
					<el-form-item class="nf-filter-actions">
						<el-button size="mini" type="primary" icon="el-icon-search" @click="select1">查询</el-button>
						<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans1">重置</el-button>
					</el-form-item>
				</el-form>
			</div>
			<div class="nf-table-card nf-dialog-table">
				<el-table v-loading="tableDataLoading" :data="userData.list">
					<el-table-column prop="chatContentId" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="userName" label="用户昵称">
						<template slot-scope="scope">
							<div class="nf-link-name" @click="updates(scope.row.userId)">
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
									<img class="nf-avatar-thumb" :src="scope.row.avatar" alt="" slot="reference">
									<img class="nf-avatar-preview" :src="scope.row.avatar" alt="">
								</el-popover>
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="content" label="信息内容" width="300">
						<template slot-scope="scope">
							<div v-if="scope.row.messageType==1" class="html1" v-html="scope.row.content"></div>
							<div v-if="scope.row.messageType==2">
								<el-popover placement="top-start" title="" trigger="hover">
									<img class="nf-avatar-thumb" :src="scope.row.content" alt="" slot="reference">
									<img class="nf-avatar-preview" :src="scope.row.content" alt="">
								</el-popover>
							</div>
							<div v-if="scope.row.messageType==3">
								<audio :src="scope.row.content" type="audio/wav" controls="controls"></audio>
							</div>
							<div v-if="scope.row.messageType==4">
								<el-popover placement="top-start" title="" trigger="hover">
									<img class="nf-avatar-thumb"
										:src="$http.adornUrl('emoji/'+scope.row.content)" alt=""
										slot="reference">
									<img class="nf-avatar-preview"
										:src="$http.adornUrl('emoji/'+scope.row.content)" alt="">
								</el-popover>
							</div>
							<div v-if="scope.row.messageType==6">
								<img class="nf-call-icon" src="../../assets/img/tonghua.png" alt="">语音通话
							</div>
							<div v-if="scope.row.messageType==5">
								<img class="nf-call-icon" src="../../assets/img/shipun.png" alt="">视频通话
							</div>
							<div v-if="scope.row.messageType==7">
								<div>
									<div>礼物名称：{{scope.row.content.giftName}}</div>
									<div>礼物图片：<img class="nf-gift-thumb" :src="scope.row.content.giftImg" alt=""></div>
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
					<el-table-column prop="voiceLength" label="通话时长(秒)">
					</el-table-column>
					<el-table-column prop="createTime" label="创建时间" width="150">
					</el-table-column>
					<el-table-column fixed='right' prop="videoStatus" label="通话状态" width="100">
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
					<el-table-column prop="createTime" label="操作" width="100" fixed="right">
						<template slot-scope="scope">
							<el-button size="mini" type="danger" :disabled="!isAuth('userList:delete')"
								@click="deleteuser(scope.row)">删除</el-button>
						</template>
					</el-table-column>
				</el-table>
				<div class="nf-pagination-wrap">
					<el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next" :total="userData.totalCount">
					</el-pagination>
				</div>
			</div>
		</el-dialog>
		<!-- 处理任务 -->
		<el-dialog title="处理任务" :visible.sync="dialogFormVisible1" center>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">任务状态：</span>
				<el-radio-group v-model="state">
					<el-radio :label="2">下架</el-radio>
					<el-radio :label="3">不下架</el-radio>
				</el-radio-group>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible1 = false">取 消</el-button>
				<el-button type="primary" @click="complainTo()">确 定</el-button>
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
				userId: '',
				content: '',
				nickName: '',
				form: {
					id: '',
					content: '',
					picture: '',
					state: ''
				},
				state: '',
				imgs: [],
				formLabelWidth: '200px',
				activeName: 'first',
				tableDataLoading: false,
				dialogFormVisible: false,
				dialogFormVisible1: false,
				tableData: {},
				userData: {},
				chatConversationId: '',
			}
		},
		methods: {
			handleSizeChange(val) {
				this.limit = val;
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val;
				this.dataSelect()
			},
			handleSizeChange1(val) {
				this.limit = val;
				this.neirongSelect(this.chatConversationId)
			},
			handleCurrentChange1(val) {
				this.page = val;
				this.neirongSelect(this.chatConversationId)
			},
			// 用户详情跳转
			updates(userid) {
				this.$router.push({
					path: '/userDetail',
					query: {
						userId: userid
					}
				})
			},
			//删除任务投诉
			deleteStair(row) {
				let delid = row.id
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl(`helpClassify/deleteClassifyById/?id=${delid}`),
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
								this.name = '';
								this.classifySelect()
							}
						})
					})
				}).catch(() => {})
			},
			// 查询
			select() {
				this.page = 1
				this.dataSelect()
			},
			// 重置
			cleans() {
				this.page = 1
				this.nickName = ''
				this.dataSelect()
			},
			// 聊天内容
			complainDetails(row) {
				this.chatConversationId = row.chatConversationId
				this.neirongSelect(this.chatConversationId)
				this.dialogFormVisible = true
			},
			select1() {
				this.page = 1
				this.neirongSelect(this.chatConversationId)
			},
			// 重置
			cleans1() {
				this.content = ''
				this.page = 1
				this.neirongSelect(this.chatConversationId)
			},
			// 处理
			amendNoticeTo() {
				this.dialogFormVisible1 = true
			},
			// 处理投诉
			complainTo() {
				this.$http({
					url: this.$http.adornUrl(`/helpComplaint/solveHelpComplaint/${this.form.id}/${this.state}`),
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
								this.dialogFormVisible = false
								this.dialogFormVisible1 = false
								this.dataSelect()
							}
						})
					}
				})
			},
			// 获取聊天会话列表
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('chat/selectChatConversationPage'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						// 'userId': this.userId
						'nickName': this.nickName
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.tableData = returnData
				})
			},
			// 获取聊天内容列表
			neirongSelect(chatConversationId) {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('chat/selectChatContent'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'chatConversationId': this.chatConversationId,
						'content': this.content
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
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
					this.userData = returnData
				})
			},
			//删除聊天
			deleteuser(row) {
				// let delid = row.userId
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('chat/deleteChatContentById?chatContentId=' + row
							.chatContentId),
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
									this.neirongSelect(this.chatConversationId)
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
		},
		mounted() {
			this.dataSelect()
		}
	};
</script>

<style scoped="scoped">
	.nf-list-page {
		min-width: 0;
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

	.nf-avatar-thumb {
		width: 50px;
		height: 50px;
		object-fit: cover;
		border-radius: 6px;
	}

	.nf-avatar-preview {
		width: 200px;
		height: 200px;
		object-fit: cover;
	}

	.nf-avatar-row-gap {
		margin-top: 5px;
	}

	.nf-call-icon {
		width: 20px;
		margin-right: 10px;
		vertical-align: middle;
	}

	.nf-gift-thumb {
		width: 30px;
		margin-right: 10px;
		vertical-align: middle;
	}

	.nf-dialog-filter {
		margin-bottom: 12px;
		box-shadow: none;
	}

	.nf-dialog-table {
		margin-bottom: 0;
	}
</style>

<style>
	.html1 p img {
		width: 50px;
		height: auto;
	}
</style>
