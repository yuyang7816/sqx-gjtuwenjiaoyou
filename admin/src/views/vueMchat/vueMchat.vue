<template>
	<div class="nf-list-page nf-mchat-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">聊天管理</span>
			<h2 class="nf-page-hero__title">聊天会话</h2>
			<p class="nf-page-hero__desc">实时查看与管理用户聊天会话，支持搜索联系人、发送消息与查看用户详情</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="searchChange">
				<el-form-item label="联系人">
					<el-input class="nf-filter-input" placeholder="搜索联系人" suffix-icon="el-icon-search"
						v-model="userName" clearable @change="changeSearch" @input="searchChange"></el-input>
				</el-form-item>
			</el-form>
		</div>

		<div class="nf-table-card nf-mchat-card">
			<div class="nf-mchat-workspace">
				<!-- 左边的聊天列表 -->
				<div class="nf-mchat-sidebar">
					<div class="nf-mchat-list" v-if="chatList">
						<div class="nf-mchat-item" :class="{ 'nf-mchat-item--active': index == current }"
							v-for="(item, index) in chatList" :key="index" @click="clickItem(item, index)">
							<div class="nf-mchat-item__main">
								<div class="nf-mchat-item__avatar">
									<img v-if="item.userHead == null || item.userHead == ''"
										src="~@/assets/img/head.png" />
									<img v-else :src="item.userHead" />
								</div>
								<div class="nf-mchat-item__info">
									<div class="nf-mchat-item__name">{{ item.userName }}</div>
									<div class="nf-mchat-item__preview">{{ item.content }}</div>
								</div>
							</div>
							<div class="nf-mchat-item__meta">
								<div class="nf-mchat-item__time" v-if="item.contentTime">
									{{ item.contentTime.substring(11, 16) }}
								</div>
								<div class="nf-mchat-item__badge" v-if="item.storeCount">{{ item.storeCount }}</div>
								<div class="nf-mchat-item__delete" @click.stop="deletes(item)"
									v-if="isAuth('vueMchat:delete')">
									<img src="~@/assets/img/delete.png" alt="" width="20" height="20" />
								</div>
							</div>
						</div>
					</div>
				</div>

				<!-- 中间的对话 -->
				<div class="nf-mchat-main">
					<div class="nf-mchat-panel">
						<div class="nf-mchat-panel__header">
							<div class="nf-mchat-panel__title">{{ name || '请选择联系人' }}</div>
							<el-button v-if="name" size="mini" type="primary" @click="updates(userId)">用户详情
							</el-button>
						</div>

						<div class="nf-mchat-panel__body" id="ele" ref="dialogue_box">
							<div v-for="(item, index) in dialogueList" :key="index" :class="
								item.sendType == '1'
									? center_wrapper_center_item
									: center_wrapper_center_item_reserve
							">
								<div class="nf-mchat-msg__avatar">
									<img v-if="item.sendType == '1' && userHead !== null" :src="userHead" />
									<img v-else-if="item.sendType == '1' && userHead == null"
										src="~@/assets/img/head.png" />
									<img v-else src="~@/assets/img/avatar.png" />
								</div>
								<!-- 文字 -->
								<div class="center-item-info_wrapper" v-if="item.type == 1">
									<div class="center-item-tip">
										<div class="center-item-info">
											{{ item.content }}
										</div>
									</div>
									<div class="center-item-time">{{ item.createTime }}</div>
								</div>
								<!-- 图片 -->
								<div class="center-item-info_wrapper" v-if="item.type == 2">
									<div class="center-item-tip">
										<div>
											<el-popover placement="top-start" title="" trigger="hover">
												<img class="nf-mchat-img-thumb" :src="item.content" alt=""
													slot="reference" />
												<img class="nf-mchat-img-preview" :src="item.content" alt="" />
											</el-popover>
										</div>
									</div>
									<div class="center-item-time">{{ item.createTime }}</div>
								</div>
								<!-- 订单 -->
								<div class="center-item-info_wrapper" v-if="item.type == 3">
									<div class="center-item-tip nf-mchat-order-card">
										<div @click="orderDetails(item.content.split(',')[2])">
											<div class="nf-mchat-order-row">
												<img :src="item.content.split(',')[0]" alt="" width="40" height="40" />
												<div class="nf-mchat-order-title">
													{{ item.content.split(",")[1] }}
												</div>
											</div>
											<p class="nf-mchat-order-meta">
												订单编号: {{ item.content.split(",")[3] }}
											</p>
											<p class="nf-mchat-order-meta">
												创建时间:{{ item.content.split(",")[4] }}
											</p>
										</div>
									</div>
									<div class="center-item-time">{{ item.createTime }}</div>
								</div>
								<!-- 商品 -->
								<div class="center-item-info_wrapper" v-if="item.type == 4">
									<div class="center-item-tip nf-mchat-goods-card">
										<div>
											<img :src="item.content.split(',')[0]" alt="" width="160" height="120" />
											<p class="nf-mchat-goods-name">
												{{ item.content.split(",")[1] }}
											</p>
											<p class="nf-mchat-goods-price">
												¥{{ item.content.split(",")[2] }}
											</p>
										</div>
									</div>
									<div class="center-item-time">{{ item.createTime }}</div>
								</div>
							</div>
						</div>

						<div class="nf-mchat-panel__footer">
							<div class="nf-mchat-toolbar">
								<div class="nf-mchat-toolbar__item">
									<el-upload class="avatar-uploader" v-model="coverImg"
										:action="$http.adornUrlUp('alioss/upload')" :show-file-list="false"
										:on-success="handleAvatarSuccess" :before-upload="beforeAvatarUpload">
										<div class="nf-mchat-toolbar__btn" title="发送文件">
											<img class="nf-mchat-toolbar__icon" src="~@/assets/img/wenjian.png" />
										</div>
									</el-upload>
								</div>
							</div>
							<el-input type="textarea" id="textarea" :rows="2" placeholder="请输入内容" v-model="content"
								@keyup.enter.native="sendTextarea(1)"></el-input>
							<el-button type="primary" size="mini" class="nf-mchat-send-btn" :disabled="!content"
								@click="sendTextarea(1)">发送
							</el-button>
						</div>
					</div>
				</div>
			</div>
		</div>
	</div>
</template>

<script>
	export default {
		data() {
			return {
				chatList: [],
				page: 1,
				size: 5,
				storeId: 0,
				targetId: "",
				userName: "",
				userId: "",
				chatId: "",
				type: "",
				current: 0,
				coverImg: "",
				sendType: "2",
				faceList: [],
				content: "",
				name: "",
				userHead: "",
				numlist: {},
				info: {
					stockDate: this.getNowTime(),
				},
				emojiShow: false,
				dialogueInfo: {},
				dialogueList: [],
				loadText: "加载中...",
				pageNum: 1,
				loadText1: "加载中...",
				pageNum1: 1,
				center_wrapper_center_item: "center_wrapper_center_item",
				center_wrapper_center_item_reserve: "center_wrapper_center_item_reserve",
			};
		},
		created() {
			this.loadEmojis();
		},
		watch: {
			$route: function(to, from) {
				if (to.name == "vueMchat") {
					let ele = document.getElementById("ele");
					this.$nextTick(() => {
						ele.scrollTop = ele.scrollHeight;
					});
				}
			},
		},
		activated() {
			let {
				userId,
				userName
			} = this.$route.query;
			if (userId && userName) {
				this.userName = userName;
				this.current = 0;
			} else {
				this.userName = "";
			}
			this.dataSelect();
			this.initWebSocket();
		},
		methods: {
			initWebSocket() {

				this.websock = new WebSocket(
				this.$http.adornWss("websocket/0"));
				this.websock.onmessage = this.websocketonmessage;
				this.websock.onerror = this.websocketonerror;
				this.websock.onopen = this.websocketonopen;
				this.websock.onclose = this.websocketclose;
			},
			websocketonopen() {
				console.log("WebSocket连接成功");
			},
			websocketonerror() {
				console.log("WebSocket连接失败");
			},
			websocketonmessage(e) {
				let msg = JSON.parse(e.data);
				this.dialogueList.push(msg);
				console.log(msg);

				let ele = document.getElementById("ele");
				this.dataSelect();
				this.$nextTick(() => {
					ele.scrollTop = ele.scrollHeight;
				});
			},
			websocketclose(e) {
				console.log("已关闭连接", e);
			},
			loadEmojis() {
				const appData = require("@/assets/img/emojis.json");
				for (let i in appData) {
					this.faceList.push(appData[i].char);
				}
			},
			getNowTime() {
				var now = new Date();
				var year = now.getFullYear();
				var month = now.getMonth();
				var date = now.getDate();
				var hour = now.getHours();
				var minute = now.getMinutes();
				var second = now.getSeconds();
				month = month + 1;
				month = month.toString().padStart(2, "0");
				date = date.toString().padStart(2, "0");
				var defaultDate = `${year}-${month}-${date} ${hour}:${minute}:${second}`;
				return defaultDate;
				this.$set(this.info, "stockDate", defaultDate);
			},
			updates(userId) {
				this.$router.push({
					path: "/userDetail",
					query: {
						userId: userId
					}
				});
			},
			orderDetails(id) {
				this.$router.push({
					path: "/orderDetails",
					query: {
						id: id
					}
				});
			},
			getEmo(index) {
				var textArea = document.getElementById("textarea");

				function changeSelectedText(obj, str) {
					if (window.getSelection) {
						textArea.setRangeText(str);
						textArea.selectionStart += str.length;
						textArea.focus();
					} else if (document.selection) {
						obj.focus();
						var sel = document.selection.createRange();
						sel.text = str;
					}
				}
				changeSelectedText(textArea, this.faceList[index]);
				this.description = textArea.value;
				this.emojiShow = false;
				return;
			},
			changeSearch(e) {
				if (!e) {
					this.userName = ""
					this.dataSelect();
				}
			},
			searchChange() {
				this.dataSelect();
			},
			clickItem(item, index) {
				this.current = index;
				this.userId = item.userId;
				this.name = item.userName;
				this.userHead = item.userHead;
				this.chatId = item.chatId;
				this.chatList[index].storeCount = 0
				this.clickItem2();
				this.initWebSocket();
			},


			clickItem2() {
				this.$http({
					url: this.$http.adornUrl("chatsContent/storeList"),
					method: "get",
					params: this.$http.adornParams({
						chatId: this.chatId,
					}),
				}).then(({
					data
				}) => {
					let returnData = data.data;
					this.dialogueList = returnData;
					let ele = document.getElementById("ele");
					this.$nextTick(() => {
						ele.scrollTop = ele.scrollHeight;
					});
				});
			},
			sendTextarea(type) {
				let data = {
					content: this.content,
					type: type,
					createTime: this.info.stockDate,
					sendType: this.sendType,
					userId: this.userId,
					storeId: this.storeId,
					chatId: this.chatId,
				};
				this.numlist = data;
				data = JSON.stringify(data);
				this.websock.send(data);
				this.content = "";
				this.dialogueList.push(this.numlist);
				let ele = document.getElementById("ele");
				this.$nextTick(() => {
					ele.scrollTop = ele.scrollHeight;
				});
				this.initWebSocket();
				this.dataSelect();
			},
			deletes(item) {
				this.$confirm(`确定删除聊天记录，删除后不能恢复?`, "提示", {
						confirmButtonText: "确定",
						cancelButtonText: "取消",
						type: "warning",
					})
					.then(() => {
						this.$http({
							url: this.$http.adornUrl(`chats/delete/?id=${item.chatId}`),
							method: "get",
							params: this.$http.adornParams({}),
						}).then(({
							data
						}) => {
							this.$message({
								message: "删除成功",
								type: "success",
								duration: 1500,
								onClose: () => {
									this.dataSelect();
								},
							});
						});
					})
					.catch(() => {});
			},
			handleAvatarSuccess(file, fileList) {
				this.coverImg = file.data;
				this.content = this.coverImg;
				this.sendTextarea(2);
			},
			dataSelect() {
				this.tableDataLoading = true;
				this.$http({
					url: this.$http.adornUrl("chats/list"),
					method: "get",
					params: this.$http.adornParams({
						userName: this.userName,
						storeId: this.storeId,
					}),
				}).then(({
					data
				}) => {
					this.tableDataLoading = false;
					let returnData = data.data;
					this.chatList = returnData;

					this.clickItem(this.chatList[this.current], this.current);
				});
			},
			beforeAvatarUpload(file) {
				var testmsg = file.name.substring(file.name.lastIndexOf('.') + 1)
				var extension;
				if (testmsg == 'png'||testmsg == 'jpg'||testmsg == 'jpeg'||testmsg == 'gif'){
					 extension = testmsg
				}
				if (!extension) {
					this.$message({
						message: "只能上传图片！",
						type: 'error'
					})
				}
				return extension;
			},
		},
		mounted() {},
		destroyed() {
			window.clearInterval(this.timer);
			if (this.websock) {
				this.websock.close();
			}
		},
	};
</script>

<style scoped lang="scss">
	.nf-mchat-page {
		min-width: 0;
	}

	.nf-filter-input {
		width: 240px;
	}

	.nf-mchat-card {
		padding: 0;
		margin-bottom: 0;
		overflow: hidden;
	}

	.nf-mchat-workspace {
		display: flex;
		min-height: 560px;
		height: calc(100vh - 280px);
		max-height: 720px;
	}

	/* 左侧联系人列表 */
	.nf-mchat-sidebar {
		width: 280px;
		flex-shrink: 0;
		border-right: 1px solid var(--nf-border, #E8EAED);
		background: var(--nf-sidebar-bg-alt, #F7F8FA);
		display: flex;
		flex-direction: column;
	}

	.nf-mchat-list {
		flex: 1;
		overflow-y: auto;
		overflow-x: hidden;
	}

	.nf-mchat-item {
		display: flex;
		justify-content: space-between;
		align-items: flex-start;
		padding: 12px 16px;
		cursor: pointer;
		border-bottom: 1px solid var(--nf-border, #E8EAED);
		background: transparent;
		transition: background-color 0.15s;
		border-left: 3px solid transparent;

		&:hover {
			background: rgba(255, 86, 182, 0.04);
		}

		&--active {
			background: var(--nf-brand-lite, #ffebf6);
			border-left-color: var(--nf-brand, #ff56b6);
		}
	}

	.nf-mchat-item__main {
		display: flex;
		min-width: 0;
		flex: 1;
	}

	.nf-mchat-item__avatar {
		flex-shrink: 0;

		img {
			width: 44px;
			height: 44px;
			border-radius: 8px;
			object-fit: cover;
		}
	}

	.nf-mchat-item__info {
		margin-left: 12px;
		min-width: 0;
		flex: 1;
	}

	.nf-mchat-item__name {
		font-size: 14px;
		font-weight: 500;
		color: var(--nf-text-primary, #292929);
		white-space: nowrap;
		overflow: hidden;
		text-overflow: ellipsis;
	}

	.nf-mchat-item__preview {
		font-size: 13px;
		color: var(--nf-text-secondary, #909090);
		margin-top: 4px;
		white-space: nowrap;
		overflow: hidden;
		text-overflow: ellipsis;
	}

	.nf-mchat-item__meta {
		display: flex;
		flex-direction: column;
		align-items: flex-end;
		flex-shrink: 0;
		margin-left: 8px;
		gap: 4px;
	}

	.nf-mchat-item__time {
		font-size: 12px;
		color: var(--nf-text-secondary, #909090);
	}

	.nf-mchat-item__badge {
		min-width: 18px;
		height: 18px;
		line-height: 18px;
		padding: 0 5px;
		border-radius: 9px;
		background: #ff4949;
		color: #fff;
		text-align: center;
		font-size: 11px;
	}

	.nf-mchat-item__delete {
		cursor: pointer;
		opacity: 0.6;
		transition: opacity 0.15s;

		&:hover {
			opacity: 1;
		}
	}

	/* 右侧聊天区 */
	.nf-mchat-main {
		flex: 1;
		min-width: 0;
		background: var(--nf-page-bg, #F4F6FA);
	}

	.nf-mchat-panel {
		height: 100%;
		display: flex;
		flex-direction: column;
	}

	.nf-mchat-panel__header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 12px 16px;
		background: var(--nf-card-bg, #fff);
		border-bottom: 1px solid var(--nf-border, #E8EAED);
		flex-shrink: 0;
	}

	.nf-mchat-panel__title {
		font-size: 16px;
		font-weight: 600;
		color: var(--nf-text-primary, #292929);
	}

	.nf-mchat-panel__body {
		flex: 1;
		overflow-y: auto;
		padding: 16px;
	}

	.nf-mchat-panel__footer {
		flex-shrink: 0;
		background: var(--nf-card-bg, #fff);
		border-top: 1px solid var(--nf-border, #E8EAED);
		padding: 12px 16px 48px;
		position: relative;
	}

	.nf-mchat-toolbar {
		display: flex;
		margin-bottom: 8px;
	}

	.nf-mchat-toolbar__btn {
		cursor: pointer;
		padding: 4px;
		border-radius: 6px;
		transition: background-color 0.15s;

		&:hover {
			background: var(--nf-brand-lite, #ffebf6);
		}
	}

	.nf-mchat-toolbar__icon {
		width: 22px;
		height: 22px;
		display: block;
	}

	.nf-mchat-send-btn {
		position: absolute;
		bottom: 12px;
		right: 16px;
		min-width: 80px;
	}

	/* 消息气泡 */
	.center_wrapper_center_item,
	.center_wrapper_center_item_reserve {
		display: flex;
		margin-bottom: 20px;
		position: relative;
	}

	.center_wrapper_center_item_reserve {
		flex-direction: row-reverse;
	}

	.nf-mchat-msg__avatar img {
		width: 40px;
		height: 40px;
		border-radius: 8px;
		object-fit: cover;
		flex-shrink: 0;
	}

	.center-item-info_wrapper {
		margin: 0 12px;
		max-width: 60%;
	}

	.center-item-tip {
		display: flex;
		align-items: center;
	}

	.center_wrapper_center_item .center-item-info {
		background: var(--nf-card-bg, #fff);
		border-radius: 8px;
		border: 1px solid var(--nf-border, #E8EAED);
	}

	.center_wrapper_center_item_reserve .center-item-info {
		background: var(--nf-brand-lite, #ffebf6);
		border-radius: 8px;
	}

	.center-item-info {
		max-width: 336px;
		font-size: 14px;
		color: var(--nf-text-regular, #333);
		line-height: 22px;
		padding: 12px 16px;
		word-wrap: break-word;
		word-break: break-all;
	}

	.center-item-time {
		font-size: 12px;
		color: var(--nf-text-secondary, #909);
		line-height: 22px;
		margin-top: 6px;
	}

	.center_wrapper_center_item_reserve .center-item-time {
		text-align: right;
	}

	.center_wrapper_center_item_reserve .center-item-tip {
		flex-direction: row-reverse;
	}

	.nf-mchat-order-card,
	.nf-mchat-goods-card {
		background: var(--nf-card-bg, #fff);
		cursor: pointer;
		padding: 10px;
		border-radius: 8px;
		border: 1px solid var(--nf-border, #E8EAED);
	}

	.nf-mchat-order-row {
		display: flex;
	}

	.nf-mchat-order-title {
		width: 145px;
		font-size: 13px;
		line-height: 20px;
		margin-left: 5px;
		overflow: hidden;
		text-overflow: ellipsis;
		display: -webkit-box;
		-webkit-line-clamp: 2;
		-webkit-box-orient: vertical;
	}

	.nf-mchat-order-meta {
		font-size: 13px;
		color: var(--nf-text-secondary, #999);
		margin: 4px 0 0;
	}

	.nf-mchat-goods-name {
		width: 160px;
		line-height: 20px;
		margin: 8px 0 0;
		font-size: 13px;
	}

	.nf-mchat-goods-price {
		color: #f56c6c;
		margin: 4px 0 0;
		font-size: 14px;
		font-weight: 500;
	}

	.nf-mchat-img-thumb {
		width: 100px;
		height: 100px;
		object-fit: cover;
		border-radius: 6px;
	}

	.nf-mchat-img-preview {
		width: 300px;
		height: 300px;
		object-fit: cover;
	}

	/* 组件样式覆盖 */
	.nf-mchat-panel__footer >>> .el-textarea__inner {
		min-height: 72px;
		resize: none;
		border: 1px solid var(--nf-border, #E8EAED);
		border-radius: 8px;
		background: var(--nf-card-bg, #fff);
		padding: 8px 12px;
	}

	.nf-mchat-panel__footer >>> .el-textarea__inner:focus {
		border-color: var(--nf-brand, #ff56b6);
	}

	.nf-mchat-send-btn.el-button--primary {
		background-color: transparent;
		border-color: var(--nf-brand, #ff56b6);
		color: var(--nf-brand, #ff56b6);
	}

	.nf-mchat-send-btn.el-button--primary:hover:not(.is-disabled) {
		background-color: var(--nf-brand-lite, #ffebf6);
		border-color: var(--nf-brand-deep, #ff23a0);
		color: var(--nf-brand-deep, #ff23a0);
	}

	.nf-mchat-send-btn.el-button--primary.is-disabled {
		background-color: transparent;
		border-color: var(--nf-border, #E8EAED);
		color: var(--nf-text-secondary, #909090);
	}
</style>

<style lang="scss">
	.el-popover {
		height: 200px;
		width: 400px;
		overflow: scroll;
		overflow-x: auto;
		font-size: 20px;
	}
</style>
