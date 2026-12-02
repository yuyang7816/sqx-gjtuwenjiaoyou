<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">消息管理</span>
			<h2 class="nf-page-hero__title">违规列表</h2>
			<p class="nf-page-hero__desc">查看直播间音视频违规审核记录，支持按状态、用户昵称与电话筛选，对待处理记录执行封号或忽略操作</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
				<el-form-item label="状态">
					<el-select v-model="statusT" class="nf-filter-input" @change="select()">
						<el-option v-for="item in classifyList" :key="item.id" :label="item.name" :value="item.id">
						</el-option>
					</el-select>
				</el-form-item>
				<!-- <el-form-item label="房间名称">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入房间名称"
						v-model="roomNameT"></el-input>
				</el-form-item> -->
				<el-form-item label="用户昵称">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入用户昵称"
						v-model="userNameT"></el-input>
				</el-form-item>
				<!-- <el-form-item label="房间编号">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入房间编号"
						v-model="roomNoT"></el-input>
				</el-form-item> -->
				<el-form-item label="用户电话">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入用户电话"
						v-model="phoneT"></el-input>
				</el-form-item>
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-search" @click="select">查询</el-button>
					<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans">重置</el-button>
				</el-form-item>
			</el-form>
		</div>

		<div class="nf-table-card">
		<el-table v-loading="tableDataLoading" :data="tableData.list">
			<el-table-column fixed="left" prop="roomAuditId" label="编号" width="80">
			</el-table-column>
			<el-table-column label="处罚分类" prop="auditType" width="80">
				<template slot-scope="scope">
					<span v-if="scope.row.auditType == 1">封禁直播间</span>
					<span v-if="scope.row.auditType == 2">封号</span>
					<span v-if="scope.row.auditType == 3">警告</span>
				</template>
			</el-table-column>
			<el-table-column prop="userName" label="用户昵称" fixed="left" width="160">
				<template slot-scope="scope">
					<div class="nf-link-name" @click="updates(scope.row.userId)"
						v-text="scope.row.userName"></div>
					<div class="nf-link-name" @click="updates(scope.row.roomUserId)"
						v-text="scope.row.roomUserName"></div>
				</template>
			</el-table-column>
			<el-table-column prop="phone" label="用户电话" width="160">
				<template slot-scope="scope">
					<div>{{scope.row.phone}}</div>
					<div>{{scope.row.roomPhone}}</div>
				</template>
			</el-table-column>
			<!-- <el-table-column prop="roomNo" label="房间编号" width="80">
			</el-table-column>
			<el-table-column prop="roomName" fixed="left" label="房间名称" width="120">
			</el-table-column> -->
			<el-table-column prop="url" label="音频/视频地址" width="200">
				<template slot-scope="scope">
					<el-popover placement="top-start" title="" trigger="hover">
						<div style="display: -webkit-box;-webkit-box-orient: vertical;-webkit-line-clamp: 3;overflow: hidden;max-height:80px;" slot="reference">{{scope.row.url}}</div>
						<div style="width: 500px;height: auto;">{{scope.row.url}}</div>
					</el-popover>
				</template>
			</el-table-column>
			<el-table-column prop="audioText" label="音频/视频内容" width="200">
				<template slot-scope="scope">
					<el-popover placement="top-start" title="" trigger="hover">
						<div style="display: -webkit-box;-webkit-box-orient: vertical;-webkit-line-clamp: 3;overflow: hidden;max-height:80px;" slot="reference">{{scope.row.audioText}}</div>
						<div style="width: 500px;height: auto;">{{scope.row.audioText}}</div>
					</el-popover>
				</template>
			</el-table-column>
			<el-table-column prop="auditContent" label="出发内容" width="200">
			</el-table-column>
			<el-table-column label="建议" prop="suggestion" width="80">
				<template slot-scope="scope">
					<span v-if="scope.row.suggestion == 'Block'">建议屏蔽</span>
					<span v-if="scope.row.suggestion == 'Review'">建议人工复审</span>
					<span v-if="scope.row.suggestion == 'Pass'">建议通过</span>
				</template>
			</el-table-column>
			<el-table-column label="状态" prop="status" width="80">
				<template slot-scope="scope">
					<span v-if="scope.row.status == 1||scope.row.status==null">待处理</span>
					<span v-if="scope.row.status == 2">已处理</span>
					<span v-if="scope.row.status == 3">已忽略</span>
				</template>
			</el-table-column>
			<el-table-column prop="createTime" label="创建时间" width="160">
			</el-table-column>
			<el-table-column prop="auditTime" label="审核时间" width="160">
			</el-table-column>
			<el-table-column label="操作" width="120" fixed="right">
				<template slot-scope="scope">
					<!-- <el-button size="mini" type="warning" @click="JiankongBtn(scope.row.roomId)">房间监控
					</el-button> -->
					<el-button size="mini" type="primary" v-if="scope.row.status==1||scope.row.status==null"
						@click="refuseClick(scope.row)">处理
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
						<span class="nf-link-name" @click="updates(scope.row)">{{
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
		<el-dialog title="处理" :visible.sync="dialogFormVisibleSh" center>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">审核结果：</span>
				<el-radio-group v-model="radio">
					<el-radio :label="1">已处理</el-radio>
					<el-radio :label="2">已忽略</el-radio>
				</el-radio-group>
			</div>
			<div style="margin-bottom: 10px;" v-if="radio==1">
				<span style="width: 200px;display: inline-block;text-align: right;">处理结果：</span>
				<el-radio-group v-model="auditType">
					<!-- <el-radio :label="1">封禁直播间</el-radio> -->
					<el-radio :label="2">封号</el-radio>
					<!-- <el-radio :label="3">警告</el-radio> -->
				</el-radio-group>
			</div>
			<div style="margin-bottom: 10px;">
				<span
					style="width: 200px;display: inline-block;text-align: right;position: relative;top: -70px;">处罚原因：</span>
				<el-input style="width:50%;" v-model="auditContent" type="textarea" :rows="4" placeholder="请输入处罚原因">
				</el-input>
			</div>
			
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisibleSh = false">取 消</el-button>
				<el-button type="primary" @click="refuseto()">确 定</el-button>
			</div>
		</el-dialog>
	</div>
</template>

<script>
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
				roomNameT: '',
				userNameT: '',
				roomUserNameT:'',
				roomNoT:'',
				phoneT:'',
				roomPhoneT:'',
				statusT:'',
				classifyList: [{
						id: '',
						name: '全部'
					},
					{
						id: 1,
						name: '待处理'
					},
					{
						id: 2,
						name: '已处理'
					},
					{
						id: 3,
						name: '已忽略'
					}
				],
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
				
				emojiShow: false,
				dialogueInfo: {},
				dialogueList: [],
				loadText: "加载中...",
				pageNum: 1,
				loadText1: "加载中...",
				pageNum1: 1,
				center_wrapper_center_item: "center_wrapper_center_item",
				center_wrapper_center_item_reserve: "center_wrapper_center_item_reserve",
				dialogFormVisibleshebieG: false,
				contentGg: '',
				titles: '',
				fangzhuData: {},
				dialogFormVisibleU: false,
				tableData: {},
				pageU:1,
				limitU:10,
				tableDataJb:{},
				dialogFormVisibleJb:false,
				dialogFormVisibleSh:false,
				radio:'',
				auditType:'',
				auditContent:'',
				roomAuditId:'',
				roomNo:'',
				userIds:'',
				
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
			
			// 查询
			select() {
				this.dataSelect()
			},
			// 重置
			cleans() {
				this.page = 1
				this.roomNameT = ''
				this.userNameT = ''
				this.roomUserNameT = ''
				this.roomNoT = ''
				this.phoneT = ''
				this.roomPhoneT = ''
				this.statusT = ''
				
				
				this.dataSelect()
			},
			
			// 获取数据列表
			dataSelect() {
				console.log('----------sssss')
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('roomAudit/selectRoomAuditList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.size,
						'userName': this.userNameT,
						'roomName': this.roomNameT,
						'status': this.statusT,
						'roomNo':this.roomNoT,
						'roomUserName':this.roomUserNameT,
						'roomPhone':this.roomPhoneT,
						'phone':this.phoneT,
						
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.tableData = returnData
				})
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
			
			// 修改公告、玩法
			disposeGg() {
				console.log('修改啦')
				if(this.contentGg==''){
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '请输入拒绝理由',
							type: 'warning'
						})
						return
				}
				
				if(this.titles == '公告'){
					this.dataRoom.announcement = this.contentGg
					var datas = {
						roomId:this.dataRoom.roomId,
						announcement:this.contentGg
					}
				}
				if(this.titles == '玩法'){
					this.dataRoom.playingMethod = this.contentGg
					var datas = {
						roomId:this.dataRoom.roomId,
						playingMethod:this.contentGg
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
			
			
			
			// ----语音房模块---------
			// 举报记录
			cleansJb() {
				this.dataSelectJb()
				this.dialogFormVisibleJb = true
				
			},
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
			JiankongBtn(roomId){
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
			//审核弹框
			refuseClick(rows) {
				
				this.radio = ''
				this.auditContent = ''
				this.auditType = ''
				this.roomNo = rows.roomNo
				this.userId = rows.userId
				this.dataRoom.roomId = rows.roomId
				this.roomAuditId = rows.roomAuditId
				this.dialogFormVisibleSh = true
			},
			//提交审核
			refuseto() {
				if (this.radio === '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请选择审核结果',
						type: 'warning'
					});
					return
				}
				if (this.radio === 1) {
					
					
					if (this.auditType === '') {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '请选择处理结果',
							type: 'warning'
						});
						return
					}
				}
				if (this.auditContent == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入处理理由',
						type: 'warning'
					});
					return
				}
				var status = ''
				if (this.radio === 1) {
					status = 1
				} else {
					status = 2
				}
			
				this.$http({
					url: this.$http.adornUrl('roomAudit/auditRoomAudit'),
					method: 'post',
					params: this.$http.adornParams({
						'ids': this.roomAuditId,
						'status': status,
						'auditContent': this.auditContent,
						'auditType':this.auditType
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.dialogFormVisibleSh = false
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.initWebSocket();
								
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

	.nf-link-name {
		color: var(--nf-brand, #ff56b6);
		cursor: pointer;
	}

	.nf-link-name:hover {
		color: var(--nf-brand-deep, #ff23a0);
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
</style>