<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">聊天管理</span>
			<h2 class="nf-page-hero__title">聊天记录</h2>
			<p class="nf-page-hero__desc">查看用户聊天消息记录，支持按昵称、内容与时间范围筛选，可删除违规消息</p>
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
				<el-form-item label="内容">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入聊天内容"
						v-model="content">
					</el-input>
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
					<el-button size="mini" type="primary" icon="el-icon-search" @click="select">查询</el-button>
					<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans">重置</el-button>
				</el-form-item>
			</el-form>
		</div>

		<el-tabs v-model="activeName" @tab-click="handleClick" class="nf-tabs-bar">
			<el-tab-pane label="消息聊天" name="first">
				<div class="nf-table-card">
					<el-table v-loading="tableDataLoading" :data="tableData.list">
						<el-table-column prop="chatContentId" label="编号" width="80">
						</el-table-column>
						<el-table-column prop="userName" label="用户昵称" width="150">
							<template slot-scope="scope">
								<div class="nf-link-name" @click="updates(scope.row.userId)">
									{{scope.row.userName ? scope.row.userName : '未绑定'}}
								</div>
							</template>
						</el-table-column>
						<el-table-column prop="title" label="用户头像" width="150">
							<template slot-scope="scope">
								<div v-if="scope.row.avatar == null || scope.row.avatar == ''">
									暂无图片
								</div>
								<div v-else>
									<el-popover placement="top-start" title="" trigger="hover">
										<img class="nf-avatar-thumb" :src="scope.row.avatar" alt=""
											slot="reference">
										<img class="nf-avatar-preview" :src="scope.row.avatar" alt="">
									</el-popover>
								</div>
							</template>
						</el-table-column>
						<el-table-column prop="content" label="信息内容" width="500">
							<template slot-scope="scope">
								<div v-if="scope.row.messageType==1" class="html1">
									<el-popover placement="top-start" title="" trigger="hover">
										<div class="nf-content-clamp"
											slot="reference" v-html="scope.row.content"></div>
										<div class="nf-content-popover" v-html="scope.row.content"></div>
									</el-popover>
								</div>
								<div v-if="scope.row.messageType==2">
									<el-popover placement="top-start" title="" trigger="hover">
										<img class="nf-avatar-thumb" :src="scope.row.content" alt=""
											slot="reference">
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
										<div>礼物图片：<img class="nf-gift-thumb"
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
						<el-table-column prop="voiceLength" label="通话时长(秒)">
						</el-table-column>
						<el-table-column prop="createTime" label="创建时间">
						</el-table-column>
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
						<el-table-column prop="createTime" label="操作" width="100">
							<template slot-scope="scope">
								<el-button size="mini" type="danger" :disabled="!isAuth('userList:delete')"
									@click="deleteuser(scope.row)">删除</el-button>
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
			</el-tab-pane>
		</el-tabs>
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

				state: '',
				imgs: [],
				formLabelWidth: '200px',
				activeName: 'first',
				tableDataLoading: false,
				tableData: {},
				userData: {},
				chatConversationId: '',
				startTime: '',
				endTime: '',
			}
		},
		methods: {
			handleClick(tab, event) {
				if (tab._props.label == '消息聊天') {
					this.page = 1
					this.limit = 10
					this.dataSelect()
				}
				if (tab._props.label == '活动聊天') {
					this.page = 1
					this.limit = 10
					this.dataSelectHd()
				}
			},
			handleSizeChange(val) {
				this.limit = val;
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val;
				this.dataSelect()
			},
			handleSizeChangeHd(val) {
				this.limit = val;
				this.dataSelectHd()
			},
			handleCurrentChangeHd(val) {
				this.page = val;
				this.dataSelectHd()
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

			// 查询
			select() {
				this.page = 1
				this.dataSelect()
			},
			// 重置
			cleans() {
				this.page = 1
				this.content = ''
				this.nickName = ''
				this.startTime = ''
				this.endTime = ''
				this.dataSelect()
			},

			// 获取聊天会话列表
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('chat/selectChatContent'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'chatConversationId': '',
						'content': this.content,
						'userName': this.nickName,
						'startTime': this.startTime,
						'endTime': this.endTime,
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
					this.tableData = returnData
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
			// 查询
			selectHd() {
				this.page = 1
				this.dataSelectHd()
			},
			// 重置
			cleansHd() {
				this.page = 1
				this.content = ''
				this.nickName = ''
				this.startTime = ''
				this.endTime = ''
				this.dataSelectHd()
			},

			// 获取聊天会话列表
			dataSelectHd() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('activityChat/selectChatContent'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'activityId': '',
						'content': this.content,
						'userName': this.nickName,
						'startTime': this.startTime,
						'endTime': this.endTime,
					})

				}).then(({
					data
				}) => {
					this.tableDataLoading = false


					let returnData = data.data;
					this.tableData = returnData
				})
			},

			//删除聊天
			deleteuserHd(row) {
				// let delid = row.userId
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl(
							'activityChat/deleteChatContentById?activityChatContentId=' + row
							.activityChatContentId),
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
									this.dataSelectHd()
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
		width: 150px;
	}

	.nf-filter-date {
		width: 180px;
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

	.nf-content-clamp {
		display: -webkit-box;
		-webkit-box-orient: vertical;
		-webkit-line-clamp: 3;
		overflow: hidden;
		max-height: 80px;
	}

	.nf-content-popover {
		width: 300px;
	}
</style>

<style>
	.html1 p img {
		width: 50px;
		height: auto;
	}
</style>
