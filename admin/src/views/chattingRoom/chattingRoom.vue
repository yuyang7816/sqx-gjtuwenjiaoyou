<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">聊天管理</span>
			<h2 class="nf-page-hero__title">房间列表</h2>
			<p class="nf-page-hero__desc">查看当前进行中的音视频通话房间，支持按用户昵称筛选，可进入房间监控或解散房间</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
				<el-form-item label="用户昵称">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入用户昵称"
						v-model="userNameT">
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
				<el-table-column prop="chatContentId" label="编号" width="80">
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
						<div v-else class="nf-avatar-second">
							<el-popover placement="top-start" title="" trigger="hover">
								<img class="nf-avatar-thumb" :src="scope.row.byAvatar" alt="" slot="reference">
								<img class="nf-avatar-preview" :src="scope.row.byAvatar" alt="">
							</el-popover>
						</div>
					</template>
				</el-table-column>
				<el-table-column prop="videoStatus" label="通话状态">
					<template slot-scope="scope">
						<span class="nf-status-tag">通话中</span>
					</template>
				</el-table-column>
				<el-table-column prop="messageTime" label="创建时间" width="160">
				</el-table-column>
				<el-table-column label="操作" width="120" fixed="right">
					<template slot-scope="scope">
						<el-button size="mini" type="primary"
							@click="updatesJiankong(scope.row)">房间监控
						</el-button>
					</template>
				</el-table-column>
			</el-table>
			<div class="nf-pagination-wrap">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
					layout="total,sizes, prev, pager, next" :total="tableData.totalCount">
				</el-pagination>
			</div>
		</div>
		<!-- 房间监控 -->
		<el-dialog title="房间监控" :visible.sync="dialogFormVisibleJk" @close="closeJiankong()" center width="1000px">
			<div style="position: relative;">
				<div style="text-align: right;">
					<el-button icon="document" size="mini" plain style='margin:5px;text-align: right;' type="danger"
						@click="deleteRoom()" :disabled="!isAuth('chattingRoom:guanli')">解散房间
					</el-button>
				</div>
				<div>
					<!-- 房主 -->
					<el-row style="margin: 15px 0;">
						<el-col :span="6" class="cards">
							<div class="box">
								<div class="box_num">
									<div class="box_color">
										<img :src="fangzhuData.avatar" class="imageName" />
										<img src="../../assets/img/fz.png" class="imageName"
											style="position: absolute;top: -8px;left: -8px;width: 65px;height: 65px;" />
									</div>
									<div class="text_color">{{fangzhuData.userName}}</div>
								</div>
							</div>
						</el-col>
						<el-col :span="6" class="cards">
							<div class="box">
								<div class="box_num">
									<div class="box_color">
										<img :src="fangzhuData.byAvatar" class="imageName" />
										<img src="../../assets/img/fzj.png" class="imageName"
											style="position: absolute;top: -8px;left: -8px;width: 65px;height: 65px;" />
									</div>
									<div class="text_color">{{fangzhuData.byUserName}}</div>
								</div>
							</div>
						</el-col>
					</el-row>
					<div style="width:100%" v-if="messageType==5">
						<div id="roomVide"
							style="width: 350px;height: auto;display:flex;margin: 3px;word-wrap: break-word;">
						</div>
					</div>
					<div style="width:100%" v-if="messageType==6 ">
						语音通话中···
					</div>

				</div>
			</div>

			<div slot="footer" class="dialog-footer">
				<el-button @click="closeJiankong()">关闭弹框</el-button>
			</div>
		</el-dialog>
		<!-- 公告 玩法 弹框 -->
		<el-dialog :title="titles" :visible.sync="dialogFormVisibleshebieG" center :modal="false" width="500px"
			top="20vh">
			<div style="margin-bottom: 10px;">
				<el-input type="textarea" id="textarea" :rows="5" placeholder="请输入" v-model="contentGg"></el-input>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisibleshebieG = false">取 消</el-button>
				<el-button type="primary" @click="disposeGg()">修 改</el-button>
			</div>
		</el-dialog>
		<el-dialog title="在线用户" :visible.sync="dialogFormVisibleU" center width="85%" :modal="false">
			<el-table v-loading="tableDataLoading" :data="chatList" height="600px">
				<el-table-column label="编号" prop="roomUserId" width="80" fixed="left">
				</el-table-column>
				<el-table-column label="用户昵称" prop="realName">
					<template slot-scope="scope">
						<span style="color: #4f9dec;cursor: pointer;" @click="updates(scope.row)">{{
								scope.row.userName ? scope.row.userName : '未绑定'
							}}</span>
					</template>
				</el-table-column>
				<el-table-column label="用户头像" prop="avatar" width="100">
					<template slot-scope="scope">
						<div v-if="scope.row.avatar == null || scope.row.avatar == ''">
							暂无图片
						</div>
						<div v-if="scope.row.avatar" style="display:flex;flex-wrap: wrap;">
							<el-popover placement="top-start" title="" trigger="hover">
								<img slot="reference" :src="scope.row.avatar" alt="" style="width: 50px; height: 50px">
								<img :src="scope.row.avatar" alt="" style="width: 200px; height: auto">
							</el-popover>
						</div>
					</template>
				</el-table-column>
				<el-table-column label="用户手机号" prop="phone">
					<template slot-scope="scope">
						<span v-if="scope.row.phone">{{ scope.row.phone }}</span>
					</template>
				</el-table-column>
				<el-table-column label="性别" prop="sex" width="80">
					<template slot-scope="scope">
						<span v-if="scope.row.sex == 1">男</span>
						<span v-else>女</span>
					</template>
				</el-table-column>
				<el-table-column label="礼物数量" prop="giftCount" width="100">
				</el-table-column>
				<el-table-column label="是否上麦" prop="isSeat" width="80">
					<template slot-scope="scope">
						<span v-if="scope.row.isSeat == 1">是</span>
						<span v-else>否</span>
					</template>
				</el-table-column>
				<el-table-column label="上麦编号" prop="seatNo" width="100">
				</el-table-column>
				<el-table-column label="状态" prop="status" width="80">
					<template slot-scope="scope">
						<span v-if="scope.row.status == 1">在线</span>
						<span v-if="scope.row.status == 2">离开</span>
					</template>
				</el-table-column>
				<el-table-column label="进入时间" prop="createTime">
				</el-table-column>
				<el-table-column fixed='right' label="操作" width="150">
					<template slot-scope="scope">
						<el-button icon="document" size="mini" plain style='margin:5px;' type="danger"
							@click="deleteBtn(scope.row)" :disabled="!isAuth('chattingRoom:tiren')">踢出房间
						</el-button>

					</template>
				</el-table-column>
			</el-table>
			<div style="text-align: center;margin-top: 10px;">
				<el-pagination :current-page="pageU" :page-size="limitU" :page-sizes="[10, 20, 30, 50, 100]"
					:total="chatListNum" layout="total,sizes, prev, pager, next,jumper" @size-change="handleSizeChangeU"
					@current-change="handleCurrentChangeU">
				</el-pagination>
			</div>
		</el-dialog>
		<el-dialog title="举报列表" :visible.sync="dialogFormVisibleJb" center width="80%">

			<el-table v-loading="tableDataLoading" :data="tableDataJb.list">
				<el-table-column prop="id" label="编号" width="80">
				</el-table-column>
				<el-table-column prop="title" label="标题">
				</el-table-column>
				<el-table-column prop="content" label="内容">
				</el-table-column>
				<el-table-column prop="userName" label="举报用户">
					<template slot-scope="scope">
						<el-button size="mini" style="color: #4f9dec;background: #fff;border: none;" type="primary"
							@click="updates(scope.row.userId)">
							{{scope.row.userName ? scope.row.userName : '未绑定'}}
						</el-button>
					</template>
				</el-table-column>
				<el-table-column prop="platform" label="直播间名称">
					<template slot-scope="scope">
						<el-button size="mini" style="color: #4f9dec;background: #fff;border: none;" type="primary"
							@click="JiankongBtn(scope.row.platformId)">
							{{scope.row.platform ? scope.row.platform : '未绑定'}}
						</el-button>
					</template>
				</el-table-column>
				<el-table-column prop="image" label="图片">
					<template slot-scope="scope">
						<div v-if="scope.row.image">
							<div v-for="(item,index) in scope.row.image.split(',')" :key="index"
								style="display: inline-block; margin: 3px;">
								<el-popover placement="top-start" title="" trigger="hover">
									<img style="width: 50px; height: 50px" :src="item" alt="" slot="reference">
									<img style="width: 300px; height: auto" :src="item" alt="">
								</el-popover>
							</div>
						</div>
					</template>
				</el-table-column>
				<el-table-column prop="createAt" label="创建时间" width="160">
				</el-table-column>
			</el-table>
			<div style="text-align: center;margin-top: 10px;">
				<el-pagination @size-change="handleSizeChangeJ" @current-change="handleCurrentChangeJ"
					:page-sizes="[5, 10, 20, 50, 100]" :page-size="limitU" :current-page="pageU"
					layout="total,sizes, prev, pager, next,jumper" :total="tableDataJb.totalCount">
				</el-pagination>
			</div>
		</el-dialog>
	</div>
</template>

<script>
	let trtc = null
	let TRTC = null
	function getTrtc() {
		if (!trtc) {
			const mod = require('trtc-sdk-v5')
			TRTC = mod.default || mod
			trtc = TRTC.create()
		}
		return trtc
	}
	export default {
		components: {
			// RoomContainer,
			// ChatRoom
		},
		data() {
			return {
				primary_equipment_name: '',
				primary_equipment_sn: '',
				equipment_gate_name: '',
				equipment_gate_sn: '',
				primary_argument_one: '',
				primary_argument_two: '',
				primary_argument_thd: '',
				gate_argument_one: '',
				gate_argument_two: '',
				gate_argument_thd: '',
				type: 0,
				size: 10,
				page: 1,
				storeName: '',
				userNameT: '',
				form: {
					storeName: '',
					logo: '',
					shipAddress: '',
					refundContact: '',
					refundMobile: '',
					shoptime: '',
				},
				isshop: true,
				formLabelWidth: '200px',
				tableDataLoading: true,
				dialogFormVisible: false,
				dialogFormVisibleshebie: false,
				tearoomId: '',
				bianhaoList: [],
				innerCode: '',
				dialogFormVisibleJk: false,
				equipment_sn: '',
				jiankongUrl: '',
				openValue2: 1,
				closeValue2: 2,
				dataRoom: {},
				userList: [],
				// 语音房弹框------
				chatList: [],
				chatListSm: [],
				chatListNum: 0,
				page: 1,
				limit: 10,
				storeId: 0,
				targetId: "",
				userName: "",
				userId: "",
				chatId: "",
				type: "",
				current: 0,
				coverImg: "",
				sendType: "2",
				// 表情包列表
				faceList: [],
				// 发送文字
				content: "",
				// 模拟对话
				name: "",
				userHead: "",
				numlist: {},
				info: {
					stockDate: this.getNowTime(), //日期
				},
				emojiShow: false,
				dialogueInfo: {},
				dialogueList: [],
				loadText: "加载中...",
				pageNum: 1,
				loadText1: "加载中...",
				pageNum1: 1,
				center_wrapper_center_item: "center_wrapper_center_item",
				center_wrapper_center_item_reserve: "center_wrapper_center_item",
				dialogFormVisibleshebieG: false,
				contentGg: '',
				titles: '',
				fangzhuData: {},
				dialogFormVisibleU: false,
				tableData: {},
				pageU: 1,
				limitU: 10,
				tableDataJb: {},
				dialogFormVisibleJb: false,
				userIds: '',
				chatListLengh: 0,
				messageType: 5, //5视频 6音频

			}
		},
		methods: {
			// 商户详情跳转
			merchDetails(rows) {
				// this.$router.push({
				// 	path: '/devicedetails',
				// 	query: {
				// 		merchantId: rows.merchant_id,
				// 		storeId: rows.tearoomId,
				// 		storeName: rows.store_name,
				// 		equipment_sn: rows.innerCode
				// 	}
				// });
			},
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

			handleSizeChange(val) {
				this.size = val
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val
				this.dataSelect()
			},
			handleSizeChangeJ(val) {
				this.limitU = val
				this.dataSelectJb()
			},
			handleCurrentChangeJ(val) {
				this.pageU = val
				this.dataSelectJb()
			},
			// select自动选择
			selectTrigger() {
				this.dataSelect()
			},
			// 查询
			select() {
				this.dataSelect()
			},
			// 重置
			cleans() {
				this.page = 1
				this.storeName = ''
				this.userNameT = ''
				this.dataSelect()
			},

			// 图标上传
			handleAvatarSuccess(file) {
				this.form.logo = file.data;
			},

			// 查看
			merchLook(row) {
				console.log(row)
				this.dialogFormVisible = true
				this.form.storeName = row.store_name
				this.form.logo = row.img
				this.form.shipAddress = row.store_address
				this.form.refundContact = row.user_info.nickname
				this.form.refundMobile = row.store_phone
				this.form.shoptime = row.store_time
			},

			disposeNoticeToshiebei() {
				this.$http({
					url: this.$http.adornUrl('tearoom/bindInnerCode'),
					method: 'post',
					data: this.$http.adornData({
						// 'type': this.type,
						'tearoomId': this.tearoomId,
						'innerCode': this.innerCode,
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
								this.dialogFormVisibleshebie = false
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
			// 获取数据列表
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('chat/selectChatConversationPage'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						// 'userId': this.userId
						'nickName': this.userNameT,
						'videoStatus':2
					})
					
					// url: this.$http.adornUrl('chat/selectChatContent'),
					// method: 'get',
					// params: this.$http.adornParams({
					// 	'page': this.page,
					// 	'limit': this.limit,
					// 	'chatConversationId': '',
					// 	'content': this.storeName,
					// 	'userName': this.userNameT,
					// 	'startTime': '',
					// 	'endTime': '',
					// 	'videoStatus': 1,
					// })

					// url: this.$http.adornUrl('room/selectRoomList'),
					// method: 'get',
					// params: this.$http.adornParams({
					// 	'page': this.page,
					// 	'limit': this.size,
					// 	'userName': this.userNameT,
					// 	'roomName': this.storeName,
					// 	'status': '',
					// })
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.tableData = returnData
				})
			},
			// 获取设备列表
			shebeiSelect() {
				this.$http({
					url: this.$http.adornUrl('room/selectGroup'),
					method: 'get',
					params: this.$http.adornParams({
						'innerCode': this.equipment_sn,
					})
				}).then(({
					data
				}) => {
					let returnData = data.data;
					this.bianhaoList = returnData.result
				})
			},
			// 监控弹框
			updatesJiankong(row) {
				this.fangzhuData = row
				this.messageType = row.messageType
				console.log(row, 'RoomContainer', row.chatContentId)
				this.dataRoom = row
				this.equipment_sn = row.chatContentId
				var sdkAppIds = Number(this.adkAppId)
				this.$http({
					url: this.$http.adornUrl('chat/selectSign'),
					method: 'get',
					params: this.$http.adornParams({
						'roomId': row.chatContentId,
						// 'roomId': '3532599',
						'userId': 1,
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						var that = this
						const trtc = getTrtc()
						console.log('================', trtc)

						try {
							trtc.enterRoom({
								strRoomId: row.chatContentId.toString(),
								scene: 'rtc',
								sdkAppId: sdkAppIds,
								userId: '1',
								userSig: data.data,
								role: 'anchor',
							});
							console.log('进房成功12121212');
						} catch (error) {
							console.error('进房失败 ' + error);
						}
						try {

							// 用户打开麦克风
							trtc.on(TRTC.EVENT.REMOTE_AUDIO_AVAILABLE, datas => {
								console.log('--------打开麦克风: ' + JSON.stringify(datas));
								const userId = datas.userId;
								this.userIds = datas.userId;
							});
							// 用户关闭麦克风
							trtc.on(TRTC.EVENT.REMOTE_AUDIO_UNAVAILABLE, event => {
								console.log('--------关闭麦克风: ' + JSON.stringify(event));
								const userId = event.userId;
							});
							// const roomEngine = trtc.enterRoom({
							// 	strRoomId: row.chatContentId.toString(),
							// 	// strRoomId: '3532599',
							// 	scene: 'live',
							// 	sdkAppId: sdkAppIds,
							// 	userId: '1',
							// 	userSig: data.data,
							// 	role:'audience',
							// 	autoReceiveVideo:true,
							// 	autoReceiveAudio:true,
							// });

							// 打开视频
							if (this.messageType == 5) {
								// roomVide
								console.log('视频--------------')
								trtc.on(TRTC.EVENT.REMOTE_VIDEO_AVAILABLE, ({
									userId,
									streamType
								}) => {
									// 为了播放视频画面，您需在 DOM 中放置一个 HTMLElement，可以是一个 div 标签，假设其 id 为 `${userId}_${streamType}`
									console.log("123456789-----------")
									const view = 'roomVide'
									// // option:{small:'250px'}
									trtc.startRemoteVideo({
										userId,
										streamType,
										view
									});

								});
							}

							// 打开音频
							if (this.messageType == 6) {
								console.log('音频-------')
								trtc.on(TRTC.EVENT.REMOTE_AUDIO_AVAILABLE, event => {
									console.log('音频--------------', event)
									const view = 'roomVide'
									const userId = event.userId
									const streamType = event.userId + 1
									// // option:{small:'250px'}
									trtc.startRemoteVideo({
										userId,
										streamType,
										view
									});
								});
							}

							// // 播放远端视频

							// trtc.on(TRTC.EVENT.REMOTE_VIDEO_AVAILABLE, ({ userId, streamType }) => {
							//   // 为了播放视频画面，您需在 DOM 中放置一个 HTMLElement，可以是一个 div 标签，假设其 id 为 `${userId}_${streamType}`
							//   const view = `${userId}_${streamType}`;
							//   console.log('---------------'+view)
							//   trtc.startRemoteVideo({ userId, streamType, view });
							// });
							this.content = '超级管理员'
							// this.sendTextarea(1,2)
							// this.dataSelectUser2()
							console.log('============', )

						} catch (error) {
							console.error('进房失败 ' + error);
						}
						// console.log('----------------: ',trtc.on());

					}
				})
				// this.loadEmojis();
				// this.initWebSocket();
				// this.dataSelectUser()
				// this.dataSelectSm()
				// this.clickItem2();
				this.dialogFormVisibleJk = true

			},
			closeJiankong() {
				console.log('----------------: ');
				this.dialogFormVisibleJk = false
				if (trtc) {
					trtc.stopLocalVideo();
					trtc.stopLocalAudio();
					trtc.exitRoom();
				}
				this.dataSelect()
				// trtc.destroy();
				// trtc = null;

			},

			// 获取adkAppId
			xianshi() {
				this.$http({
					url: this.$http.adornUrl('app/common/type/814'),
					method: 'get',
					data: this.$http.adornData({})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.adkAppId = data.data.value
					}
				})
			},
			// ----语音房模块---------
			initWebSocket() {

				this.websock = new WebSocket(
					this.$http.adornWss('roomChatSocket/0/' + this.dataRoom.roomId)
					// 'ws://192.168.0.132:8180/sqx_fast/roomChatSocket/0/'+this.dataRoom.roomId
				); //这个连接ws://固定，后面的根据自己的IP和端口进行改变，我设置监听的就是8081
				// this.websock = new WebSocket("ws://yungameadmin.xianmxkj.com/ws/websocket/0");
				this.websock.onmessage = this.websocketonmessage;
				this.websock.onerror = this.websocketonerror;
				this.websock.onopen = this.websocketonopen;
				this.websock.onclose = this.websocketclose;
			},
			websocketonopen() {
				// 连接建立之后执行send方法发送数据，这个和自己的后端沟通好需要传什么数据，我的是要进行token验证
				console.log("WebSocket连接成功");
			},
			websocketonerror() {
				//连接错误
				console.log("WebSocket连接失败");
			},
			websocketonmessage(e) {
				// 数据接收
				// let msg = JSON.parse(e.data);
				// this.dialogueList.push(msg);
				/* console.log(msg);
				if(msg.type==1||msg.type==5){
					this.dataSelectUser();
				}else if(msg.type==4||msg.type==7||msg.type==9){
					this.dataSelectSm();
				}else if(msg.type==4||msg.type==7){
					
				}
				
				let ele = document.getElementById("ele");
				this.dataSelectUser();
				this.$nextTick(() => {
					ele.scrollTop = ele.scrollHeight;
				}); */
				// this.dataRoom.roomId = 328
				this.clickItem2();
			},
			websocketclose(e) {
				// 关闭连接
				console.log("已关闭连接", e);
			},
			//加载表情，存放到表情列表中
			loadEmojis() {
				const appData = require("@/assets/img/emojis.json");
				for (let i in appData) {
					this.faceList.push(appData[i].char);
				}
			},
			//处理默认选中当前日期
			getNowTime() {
				var now = new Date();
				var year = now.getFullYear(); //得到年份
				var month = now.getMonth(); //得到月份
				var date = now.getDate(); //得到日期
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

			// 获取用户点击之后的标签 ，存放到输入框内
			getEmo(index) {
				var textArea = document.getElementById("textarea");

				function changeSelectedText(obj, str) {
					if (window.getSelection) {
						// 非IE浏览器
						textArea.setRangeText(str);
						// 在未选中文本的情况下，重新设置光标位置
						textArea.selectionStart += str.length;
						textArea.focus();
					} else if (document.selection) {
						// IE浏览器
						obj.focus();
						var sel = document.selection.createRange();
						sel.text = str;
					}
				}
				changeSelectedText(textArea, this.faceList[index]);
				this.description = textArea.value; // 要同步data中的数据
				// console.log(this.faceList[index]);
				this.emojiShow = false;
				return;
			},
			clickItem2() {
				this.$http({
					url: this.$http.adornUrl("room/selectRoomChatList"),
					method: "get",
					params: this.$http.adornParams({
						'page': 1,
						'limit': 100,
						'roomId': this.dataRoom.roomId,
					}),
				}).then(({
					data
				}) => {
					console.log('````````````````````', data.data)
					let returnData = data.data;
					for (var i in returnData.list) {
						if (returnData.list[i].messageType == 3) {
							var a = JSON.parse(data.data.list[i].content)
							console.log('aaaaa', a)
							// var b = JSON.parse(a)
							if (data.data.list[i].content) {
								data.data.list[i].content = a
							}
						}
					}
					this.dialogueList = returnData.list.reverse();
					let ele = document.getElementById("ele");
					this.$nextTick(() => {
						ele.scrollTop = ele.scrollHeight;
					});
				});
			},
			// 点击发送
			sendTextarea(type, messageType) {
				if (!messageType) {
					messageType = type
				}
				let data = {
					content: this.content,
					type: type,
					messageType: messageType,
					createTime: this.info.stockDate,
					sendType: this.sendType,
					userId: 0, //this.userId
					storeId: this.storeId,
					chatId: this.chatId,
				};
				console.log('data', data, )
				this.numlist = data;
				data = JSON.stringify(data);
				this.websock.send(data);
				this.content = "";
				this.dialogueList.push(this.numlist);
				let ele = document.getElementById("ele");
				this.$nextTick(() => {
					ele.scrollTop = ele.scrollHeight;
				});
				// this.initWebSocket();
				// this.dataSelectUser();
				// this.clickItem2()
			},

			// 上传成功
			handleAvatarSuccess(file, fileList) {
				this.coverImg = file.data;
				this.content = this.coverImg;
				this.sendTextarea(2);
			},
			// 获取左边实时聊天用户列表
			dataSelectUser() {
				this.tableDataLoading = true;

				this.$http({
					url: this.$http.adornUrl('room/selectRoomUserList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.pageU,
						'limit': this.limitU,
						'roomId': this.dataRoom.roomId,
						'status': 1,
					})
				}).then(({
					data
				}) => {

					this.tableDataLoading = false;
					let returnData = data.data;
					this.chatList = returnData.list;
					this.chatListNum = returnData.totalCount
					console.log('-----------', returnData.list)
				});
			},
			dataSelectUser2() {
				this.$http({
					url: this.$http.adornUrl('room/selectRoomUserList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.pageU,
						'limit': this.limitU,
						'roomId': this.dataRoom.roomId,
						'status': 1,
						'isSeat': 2,

					})
				}).then(({
					data
				}) => {

					let returnData = data.data;
					this.chatListLengh = returnData.list.length;
					this.$forceUpdate()
				});
			},

			// 获取上麦人员
			dataSelectSm() {
				this.$http({
					url: this.$http.adornUrl('room/selectRoomUserList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': 1,
						'limit': 10,
						'roomId': this.dataRoom.roomId,
						'status': 1,
						'isSeat': 1,
					})
				}).then(({
					data
				}) => {

					let returnData = data.data;
					this.chatListSm = returnData.list;
					this.dataSelectFjxx()
				});
			},
			// 获取房主信息
			dataSelectFjxx() {

				this.$http({
					url: this.$http.adornUrl('room/selectCreateRoomUser'),
					method: 'get',
					params: this.$http.adornParams({
						'roomId': this.dataRoom.roomId,
					})
				}).then(({
					data
				}) => {

					let returnData = data.data;
					this.fangzhuData = returnData;
					if (this.chatListSm.length > 0) {
						for (var i in this.chatListSm) {
							if (this.fangzhuData.userId == this.chatListSm[i].userId) {
								this.fangzhuData.giftCount = this.chatListSm[i].giftCount
							}
						}
					}
				});
			},
			// 验证只能上传音频
			beforeAvatarUpload(file) {
				var testmsg = file.name.substring(file.name.lastIndexOf('.') + 1)
				var extension;
				if (testmsg == 'png' || testmsg == 'jpg' || testmsg == 'jpeg' || testmsg == 'gif') {
					extension = testmsg
				}
				// const extension = testmsg==='png'
				if (!extension) {
					this.$message({
						message: "只能上传图片！",
						type: 'error'
					})
				}
				return extension;
			},
			// 公告弹框
			ggBtn() {
				console.log()
				this.titles = '公告'
				this.contentGg = this.dataRoom.announcement
				this.dialogFormVisibleshebieG = true

			},
			// 玩法弹框
			wfBtn() {
				this.titles = '玩法'
				this.contentGg = this.dataRoom.playingMethod
				this.dialogFormVisibleshebieG = true
			},
			// 修改公告、玩法
			disposeGg() {
				console.log('修改啦')
				if (this.contentGg == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入拒绝理由',
						type: 'warning'
					})
					return
				}

				if (this.titles == '公告') {
					this.dataRoom.announcement = this.contentGg
					var datas = {
						roomId: this.dataRoom.roomId,
						announcement: this.contentGg
					}
				}
				if (this.titles == '玩法') {
					this.dataRoom.playingMethod = this.contentGg
					var datas = {
						roomId: this.dataRoom.roomId,
						playingMethod: this.contentGg
					}
				}
				this.$http({
					url: this.$http.adornUrl('room/updateRoom'),
					method: 'post',
					data: this.$http.adornData(datas)
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.$message({
							message: '操作成功',
							type: 'success'
						});
						this.dialogFormVisibleshebieG = false

					} else {
						this.$message.error(data.msg);
					}
				})
			},
			// 查看在线用户
			peopleBtn() {
				this.page = 1
				// this.dataSelectUser()
				this.dialogFormVisibleU = true
			},
			handleSizeChangeU(val) {
				this.limitU = val
				this.dataSelectUser()
			},
			handleCurrentChangeU(val) {
				this.pageU = val
				this.dataSelectUser()
			},
			// 踢出房间
			deleteBtn(row) {
				this.$confirm('确定要将该用户踢出房间吗？', '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('room/roomRemoveUser'),
						method: 'get',
						params: this.$http.adornParams({
							'userId': row.userId,
							'roomNo': this.dataRoom.roomNo,
						})
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.$message({
								message: '操作成功',
								type: 'success'
							});
							this.sendTextarea(14);
							// this.dataSelectUser()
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
			// 解散房间
			deleteRoom() {
				this.$confirm('确定要解散房间吗？', '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('chat/updateChatContent'),
						method: 'post',
						params: this.$http.adornParams({
							'chatContentId': this.equipment_sn,
							'videoStatus': 5,
							'voiceLength': 0,
							'minute': 0,
						})
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.dialogFormVisibleJk = false
							this.$message({
								message: '操作成功',
								type: 'success'
							});
							this.sendTextarea(18);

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
			// ----语音房模块---------
			// 举报记录
			// cleansJb() {
			// 	this.dataSelectJb()
			// 	this.dialogFormVisibleJb = true

			// },
			// 获取举报记录
			dataSelectJb() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl(`message/selectMessageByType`),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.pageU,
						'limit': this.limitU,
						'state': 100,
						'platform': ''
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.tableDataJb = returnData

				})
			},
			// 跳转直播间
			JiankongBtn(roomId) {
				this.$http({
					url: this.$http.adornUrl('room/selectRoomDetails'),
					method: 'get',
					params: this.$http.adornParams({
						'roomId': roomId,
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.updatesJiankong(data.data)
					} else {
						this.$message.error(data.msg);
					}
				})
			},
		},
		mounted() {

			this.xianshi()
			this.dataSelect()
		},
		destroyed() {
			window.clearInterval(this.timer);
			if (this.websock) {
				this.websock.close(); // 页面销毁后断开websocket连接
			}
		},
	}
</script>

<style scoped="scoped">
	.nf-list-page {
		min-width: 0;
	}

	.nf-filter-input {
		width: 160px;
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

	.nf-avatar-second {
		margin-top: 5px;
	}

	.nf-status-tag {
		display: inline-block;
		padding: 2px 8px;
		font-size: 12px;
		line-height: 18px;
		color: var(--nf-brand-deep, #ff23a0);
		background: var(--nf-brand-lite, #ffebf6);
		border-radius: 4px;
	}
</style>
<style scoped>
	.whole-wrapper {
		display: flex;
		background: #fff;
		height: 450px;
		position: relative;
	}

	.top-group {
		padding-bottom: 30px;
		padding-top: 10px;
	}

	/* 左边部分 */
	.left_whole_wrapper {
		display: flex;
		flex-direction: column;
		width: 24%;
	}

	.left_wrapper {
		flex: 1;
		background-color: #ebe9e8;
	}

	.left-item {
		display: flex;
		justify-content: space-between;
		padding: 18px 24px;
		background-color: #e9e7e6;
	}

	.left-item.blue {
		background-color: #c3c3c4;
	}

	.active {
		background: #ebebeb;
	}

	.left-item-left {
		display: flex;
	}

	.left-item-head>img {
		width: 48px;
		height: 48px;
	}

	.left-item-info {
		margin-left: 12px;
		max-width: 135px;
		display: flex;
		flex-direction: column;
		justify-content: space-around;
	}

	.left-item-info_title {
		font-size: 14px;
		font-family: PingFang SC, PingFang SC-Regular;
		font-weight: 400;
		text-align: left;
		color: #292929;
		/* 文字超出处理 */
		white-space: nowrap;
		overflow: hidden;
		text-overflow: ellipsis;
	}

	.left-item-info_content {
		font-size: 14px;
		font-family: PingFang SC, PingFang SC-Regular;
		font-weight: 400;
		text-align: left;
		color: #909090;
		margin-top: 4px;
		/* 文字超出处理 */
		white-space: nowrap;
		overflow: hidden;
		text-overflow: ellipsis;
	}

	.left-item-time {
		display: flex;
		flex-direction: column;
		text-align: right;
		align-items: flex-end;
	}

	.left-item-time-time {
		font-size: 14px;
		font-family: PingFang SC, PingFang SC-Regular;
		font-weight: 400;
		text-align: right;
		color: #909090;
	}

	.left-item-time-number {
		width: 20px;
		height: 20px;
		line-height: 20px;
		border-radius: 50%;
		background: #ff4949;
		color: #ffffff;
		text-align: center;
		font-size: 12px;
		font-family: PingFang SC, PingFang SC-Regular;
		font-weight: 400;
		margin-top: 5px;
	}

	.search {
		padding: 10px 24px;
		/* height: 5%; */
		background-color: #eeebe8;
	}

	/* 中间部分*/
	.center_whole_wrapper {
		flex: 1;
		background: #f5f5f5;
	}

	.center_wrapper {
		height: 100%;
		display: flex;
		flex-direction: column;
	}

	.center_wrapper_top {
		display: flex;
		align-items: center;
		padding: 30px 24px;
		flex: 1;
		position: relative;
	}

	.center_wrapper_top_name {
		font-size: 18px;
		font-family: PingFang SC, PingFang SC-Bold;
		font-weight: 700;
		text-align: left;
		color: #292929;
	}

	.center_wrapper_top_number {
		font-size: 14px;
		font-family: PingFang SC, PingFang SC-Regular;
		font-weight: 400;
		text-align: left;
		color: #292929;
		margin-left: 12px;
	}

	.center_wrapper_center {
		flex: 10;
		padding: 30px 24px 0px 24px;
		border-top: 1px solid #ececec;
		border-bottom: 1px solid #ececec;
	}

	.center_wrapper_center_item {
		display: flex;
		margin-bottom: 32px;
	}

	.center_wrapper_right {
		flex: 4;
		background-color: #ffffff;
		padding: 20px 20px;
		position: relative;
		border-right: 1px solid #ececec;
		border-bottom: 1px solid #ececec;
	}

	.center-item-info_wrapper {
		margin: 0px 16px;
	}

	.center-item-tip {
		display: flex;
		align-items: center;
	}

	.error-tip>img {
		width: 20px;
		margin: 0 10px;
	}

	.center_wrapper_center_item .center-item-info {
		background: #ffffff;
		border-radius: 3px;
	}

	.center_wrapper_center_item_reserve .center-item-info {
		background: #9eea6a;
		border-radius: 3px;
	}

	.center-item-info {
		max-width: 336px;
		font-size: 14px;
		font-family: PingFang SC, PingFang SC-Regular;
		font-weight: 400;
		text-align: left;
		color: #333333;
		line-height: 22px;
		padding: 16px;
	}

	.center-item-time {
		font-size: 12px;
		font-family: PingFang SC, PingFang SC-Regular;
		font-weight: 400;
		text-align: left;
		color: #909090;
		line-height: 22px;
		margin-top: 12px;
	}

	/* 反向样式开始*/
	.center_wrapper_center_item_reserve {
		display: flex;
		flex-direction: row-reverse;
		margin-bottom: 32px;
	}

	.center_wrapper_center_item_reserve .center-item-time {
		text-align: right;
	}

	.center_wrapper_center_item_reserve {
		display: flex;
		flex-direction: row-reverse;
		margin-bottom: 32px;
	}

	.center_wrapper_center_item_reserve .center-item-tip {
		display: flex;
		flex-direction: row-reverse;
		align-items: center;
	}

	.center_wrapper_center_item_reserve .error-tip>img {
		width: 20px;
		margin: 0 10px;
	}

	/* 反向样式结束*/

	/* 右边样式 */
	.right_whole_wrapper {
		background: #fff;
	}

	.right_wrapper {
		flex: 1;
	}

	.right_wrapper_center {
		border: none;
		color: #909090;
	}

	.center-item-name {
		font-size: 12px;
	}

	.center-item-info {
		word-wrap: bre省钱兄-word;
		word-bre省钱兄: bre省钱兄-all;
	}

	.center-item-info_img {
		width: 150px;
		/* height: 100px; */
	}

	.center-item-info_img>img {
		width: 100%;
		height: 100%;
	}

	/* 几个图标 */
	.icon-list {
		display: flex;
	}

	.icon-list>div:not(:first-child) {
		margin-left: 15px;
	}

	.icon-item-img {
		width: 25px;
	}

	/* 修改组件样式 */
	.whole-wrapper>>>.el-input__inner {
		border-radius: 5px;
	}

	.whole-wrapper>>>.el-textarea__inner {
		min-height: 80px;
		resize: none;
		border: none;
		background: #ffffff;
		padding: 5px 0px;
	}

	.whole-wrapper>>>.el-button--primary {
		width: 100px;
		height: 40px;
		position: absolute;
		bottom: 20px;
		right: 20px;
	}

	.loading {
		text-align: center;
		color: #909090;
	}

	.loading span {
		margin-left: 10px;
	}

	.center_wrapper_center_item_reserve,
	.center_wrapper_center_item {
		position: relative;
	}

	.center_wrapper_center_item_reserve .center-item-info::after {
		content: "";
		position: absolute;
		right: 55px;
		top: 12px;
		width: 0;
		height: 0;
		border: 5px solid #9eea6a;
		border-top-color: transparent;
		border-right-color: transparent;
		border-bottom-color: transparent;
	}

	.center_wrapper_center_item .center-item-info::after {
		content: "";
		position: absolute;
		left: 55px;
		top: 12px;
		width: 0;
		height: 0;
		border: 5px solid #ffffff;
		border-top-color: transparent;
		border-left-color: transparent;
		border-bottom-color: transparent;
	}
</style>
<style lang="scss">
	/* el-popover是和app同级的，所以scoped的局部属性设置了无效 */
	/* 需要设置全局style */
	.el-popover {
		height: 200px;
		width: 400px;
		overflow: scroll;
		overflow-x: auto;
		font-size: 20px;
	}

	.box {
		// padding: 44px;
		// border: 1px solid #eee;
		// margin: 15px 10px;
	}

	.box_num {
		font-size: 14px;
		color: #66b1ff;
	}

	.box_num .box_color {
		color: #333;
		font-size: 14px;
		margin-bottom: 15px;
		position: relative;
	}

	.box_num div span {
		font-size: 20px;
		margin-left: 5px;
	}

	.text_color {
		color: #999;
	}

	.text_color span {
		margin-right: 5px;
	}

	.imageName {
		width: 50px;
		height: 50px;
		border-radius: 50%;
	}

	.images {
		// box-shadow: 0px 0px 8px 1PX #9c80ef;
		border: 2px solid #9c80ef;
	}
</style>