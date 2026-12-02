<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">俱乐部管理</span>
			<h2 class="nf-page-hero__title">俱乐部列表</h2>
			<p class="nf-page-hero__desc">管理俱乐部信息，支持查看、添加、修改与删除俱乐部，维护绑定用户、名称、地址与图片</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-s-operation"></i>
				<span>快捷操作</span>
			</div>
			<el-form :inline="true" class="nf-filter-form">
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-refresh" @click="handleClick()">刷新</el-button>
					<el-button size="mini" type="primary" icon="el-icon-plus"
						:disabled="!isAuth('clubList:add')" @click="classAdd(0)">添加</el-button>
				</el-form-item>
			</el-form>
		</div>

		<el-tabs v-model="activeName" @tab-click="handleClickT" class="nf-tabs-bar">
			<el-tab-pane label="俱乐部列表" name="first">
				<div class="nf-table-card">
					<el-table v-loading="tableDataLoading" :data="tableData.records">
						<el-table-column prop="infoId" label="编号" width="80">
						</el-table-column>
						<el-table-column prop="nickName" label="用户昵称">
							<template slot-scope="scope">
								<span class="nf-link-name"
									@click="updatesvideo(scope.row.userId)">{{scope.row.userName?scope.row.userName:'未绑定'}}</span>
							</template>
						</el-table-column>
						<el-table-column prop="clubName" label="俱乐部名称" width="150">
						</el-table-column>
						<el-table-column prop="clubLogo" label="俱乐部图片" width="80">
							<template slot-scope="scope">
								<img v-if="scope.row.clubLogo &&scope.row.clubLogo!=''" :src="scope.row.clubLogo" width="40"
									height="40" class="nf-club-logo" />
								<span v-else>暂无图片</span>
							</template>
						</el-table-column>
						<el-table-column prop="clubProvince" label="省">
						</el-table-column>
						<el-table-column prop="clubCity" label="市">
						</el-table-column>
						<el-table-column prop="clubDistrict" label="区">
						</el-table-column>
						<el-table-column prop="clubAddress" label="详细地址">
						</el-table-column>
						<!-- <el-table-column prop="status" label="状态" width="100">
							<template slot-scope="scope">
								<el-switch v-model="scope.row.status" @change="change(scope.row.id,scope.row.status)"
									:disabled="!isAuth('clubList:update')" :active-value="openValue2"
									:inactive-value="closeValue2" active-color="#13ce66" inactive-color="#ff4949">
								</el-switch>
							</template>
						</el-table-column> -->
						<el-table-column prop="createTime" label="创建时间" width="160">
						</el-table-column>
						<el-table-column label="操作" prop="id" width="170" align="center">
							<template slot-scope="scope">
								<el-button size="mini" type="primary" :disabled="!isAuth('clubList:update')"
									@click="classAdd(scope.row)">修改
								</el-button>
								<el-button size="mini" type="danger" :disabled="!isAuth('clubList:delete')"
									@click="classdelete(scope.row)">删除
								</el-button>
							</template>
						</el-table-column>
					</el-table>
					<div class="nf-pagination-wrap">
						<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
							:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
							layout="total,sizes, prev, pager, next,jumper" :total="tableData.total">
						</el-pagination>
					</div>
				</div>
			</el-tab-pane>
			
			<!-- 添加、修改活动类型 -->
			<el-dialog :title="titles" :visible.sync="dialogFormVisible9" center width="80%">
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">绑定用户：</span>
					<el-input v-model="nickName1" @focus="userselect" style="width:50%;" placeholder="请选择绑定用户">
					</el-input>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">俱乐部名称：</span>
					<el-input style="width:50%;" v-model="clubName" type="text" placeholder="请输入俱乐部名称"></el-input>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">省市区：</span>
					<el-cascader style="width:50%" size="large" :options="options" ref="cascaderAddr" v-model="storeAddress"
						:placeholder="storeAddre" @change="handleChange55" :value="storeAddre">
					</el-cascader>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">详细地址：</span>
					<el-input v-model="clubAddress"type="text" style="width:50%;"
						placeholder="请输入详细地址">
					</el-input>
				</div>
				<div style="margin-bottom: 10px;display:flex;">
					<span style="width: 200px;display: inline-block;text-align: right;">俱乐部图片：</span>
					<div
						style=" width:148px;height:148px;border: 1px dashed #c0ccda;border-radius: 6px;text-align: center;line-height: 148px;">
						<el-upload class="avatar-uploader" v-model="clubLogo"
							:action="$http.adornUrlUp('alioss/upload')" :show-file-list="false"
							:on-success="handleAvatarSuccess1" :on-progress="onprogress2">
							<!-- <el-progress type="circle" :percentage="100" status="success"></el-progress> -->
							<img v-if="clubLogo!=''&&percentage2==100" :src="clubLogo" class="avatar"
								style="border-radius: 6px;width: 148px;height: 148px;" />
							<i v-else class="el-icon-plus avatar-uploader-icon iconss"></i>
							<el-progress v-if="percentage2>0&&percentage2<100" type="circle" :percentage="percentage2">
							</el-progress>
						</el-upload>
					</div>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisible9 = false">取 消</el-button>
					<el-button type="primary" @click="refuseto1()">确 定</el-button>
				</div>
			</el-dialog>
			<!-- 用户列表 -->
			<el-dialog title="用户列表" :visible.sync="dialogFormVisible3" center width="70%">
				<div style="margin:5px;display: inline-block;">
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
					<el-table-column prop="nickName" label="昵称">
						<template slot-scope="scope">
							<span style="color: #f56c6c;">{{scope.row.userName ? scope.row.userName : '未设置'}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="phone" label="手机号">
						<template slot-scope="scope">
							<span>{{scope.row.phone ? scope.row.phone : '未绑定'}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="createTime" label="创建时间">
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
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="size1" :current-page="page1"
						layout="total,sizes, prev, pager, next,jumper" :total="userIds.totalCount">
					</el-pagination>
				</div>
			</el-dialog>
		</el-tabs>
	</div>
</template>

<script>
	// import {
	// 	quillEditor
	// } from 'vue-quill-editor'
	// import 'quill/dist/quill.core.css'
	// import 'quill/dist/quill.snow.css'
	// import 'quill/dist/quill.bubble.css'
	// import quillConfig from './quill-config.js'
	import axios from 'axios';
	import {
		jsonp
	} from 'vue-jsonp'
	import {
		provinceAndCityData,
		regionData,
		provinceAndCityDataPlus,
		regionDataPlus,
		CodeToText,
		TextToCode
	} from 'element-china-area-data'
	var cityOptions = []
	var geocoder, map, markersArray = [];
	export default {
		components: {
			// quillEditor
		},
		data() {
			return {
				size: 5,
				page: 1,
				limit: 10,
				openValue2: 0,
				closeValue2: 1,
				activeName: 'first',
				tableDataLoading: true,
				dialogFormVisible9: false,
				id: '',
				percentage2: 0, //进度条
				gameId: '', //游戏id
				tableData: {},
				titles: '添加活动类型',
				clubName: '',
				infoId: '',
				clubLogo: '',
				gameDetails: '',
				clubProvince:'',
				clubCity:'',
				clubDistrict:'',
				clubAddress:'',
				
				gameStatus: '',
				gameType: 1,
				activityType: '',
				activeName: 'first',
				
				options: regionData,
				storeAddress: [],
				storeAddre: '请选择城市',
				
				nickName: '',
				nickName1: '',
				nickName2: '',
				userIds: {}, //用户列表
				userIdss: '', //用户id
				phone1:'',
				tableDataLoading4: false,
				dialogFormVisible3:false,
				size1: 10,
				page1: 1,
			}
		},
		methods: {
			// tabs切换
			handleClickT(tab, event) {
				if (tab._props.label == '俱乐部列表') {
					this.page = 1
					this.limit = 10
					this.activityType = ''
					this.classSelect()
				}
				// if (tab._props.label == '其他活动') {
				// 	this.page = 1
				// 	this.limit = 10
				// 	this.activityType = 2
				// 	this.classSelect()
				// }


			},
			handleSizeChange2(val) {
				this.size1 = val
				this.userClass()
			},
			handleCurrentChange2(val) {
				this.page1 = val
				this.userClass()
			},
			handleSizeChange(val) {
				this.limit = val
				this.classSelect()
			},
			handleCurrentChange(val) {
				this.page = val
				this.classSelect()
			},
			handleClick() {
				this.page = 1
				this.classSelect()
			},
			// 封面图片上传
			handleAvatarSuccess1(file) {
				this.clubLogo = file.data;
			},
			onprogress2(event, file, fileList) {
				console.log('event, file, fileList', parseInt(event.percent))
				this.percentage2 = parseInt(event.percent)
			},
			// 获取活动类型数据
			classSelect() {
				this.$http({
					url: this.$http.adornUrl('admin/clubInfo/getClubInfoList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'clubName':this.activityType,
					})
				}).then(({
					data
				}) => {
					console.log('', data)
					if (data.code == 0) {
						this.tableDataLoading = false
						let returnData = data.data
						this.tableData = returnData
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
			// 添加
			classAdd(row) {
				console.log('row', row)
				if (row != 0) {
					this.titles = '修改'
					this.clubName = row.clubName
					this.infoId = row.infoId
					this.clubLogo = row.clubLogo
					// if (row.gameDetails) {
					// 	this.gameDetails = row.gameDetails
					// } else {
					// 	this.gameDetails = ''
					// }
					this.clubProvince = row.clubProvince
					this.clubCity = row.clubCity
					this.clubDistrict = row.clubDistrict
					this.clubAddress = row.clubAddress
					this.storeAddress = []
					this.storeAddre = this.clubProvince+'/'+this.clubCity+'/'+this.clubDistrict
					this.userIdss = row.userId
					this.nickName1 = row.userName
					// this.gameStatus = row.status
					// this.gameType = row.gameType
					this.percentage2 = 100
				} else {
					this.titles = '添加'
					this.clubName = ''
					this.infoId = ''
					this.clubLogo = ''
					// this.gameStatus = 0
					// this.gameType = ''
					// this.gameDetails = ''
					this.clubProvince = ''
					this.clubCity = ''
					this.clubDistrict = ''
					this.clubAddress = ''
					this.storeAddress = []
					this.storeAddre = '请选择城市'
					this.userIdss = ''
					this.nickName1 = ''
					
				}
				this.dialogFormVisible9 = true
			},
			// 获取省市区
			handleChange55(value) {
				value = this.$refs['cascaderAddr'].currentLabels
				this.clubProvince = value[0]
				this.clubCity = value[1]
				this.clubDistrict = value[2]
				if (this.clubCity == '市辖区') {
					this.clubCity = this.clubProvince
				}
				console.log(this.$refs['cascaderAddr'].currentLabels)
			},
			// 启用与否
			change(id, status) {
				this.$http({
					url: this.$http.adornUrl(`game/enableGameName`),
					method: 'get',
					params: this.$http.adornParams({
						'id': id,
						'status': status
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
								this.classSelect()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {
								this.classSelect()
							}
						})
					}
				})
			},
			// 提交修改、添加活动类型
			refuseto1() {
				if (this.userIdss == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请选择用户',
						type: 'warning'
					})
					return
				}
				if (this.clubProvince == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请选择省市区',
						type: 'warning'
					})
					return
				}
				if (this.clubAddress == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入详细地址',
						type: 'warning'
					})
					return
				}
				if (this.clubName == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入俱乐部名称',
						type: 'warning'
					})
					return
				} else if (this.clubLogo == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请上传俱乐部图片',
						type: 'warning'
					})
					return clubLogo
				} else {
					if (this.titles == '添加') {
						var urls = 'admin/clubInfo/saveClubInfo'
					} else {
						var urls = 'admin/clubInfo/saveClubInfo'
					}
					this.$http({
						url: this.$http.adornUrl(urls),
						method: 'post',
						params: this.$http.adornParams({
							'clubName': this.clubName,
							'status': this.gameStatus,
							'clubLogo': this.clubLogo,
							'infoId': this.infoId,
							// 'gameType': this.gameType,
							// 'gameDetails': this.gameDetails,
							// 'activityType':this.activityType,
							'clubProvince':this.clubProvince,
							'clubCity':this.clubCity,
							'clubDistrict':this.clubDistrict,
							'clubAddress':this.clubAddress,
							'userId':this.userIdss
							
							
						})
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.dialogFormVisible9 = false
							this.$message({
								message: '操作成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.clubName = ''
									this.classSelect()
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
			// 删除活动类型
			classdelete(row) {
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('admin/clubInfo/deleteClubInfo'),
						method: 'post',
						params: this.$http.adornParams({
							'infoId':row.infoId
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
									this.classSelect()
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
			// 获取用户列表弹框
			userselect() {
				this.dialogFormVisible3 = true
				
				this.userClass()
			},
			// 获取用户列表
			userClass() {
				this.tableDataLoading4 = true
				this.$http({
					// url: this.$http.adornUrl('userCertification/queryUserCertification'),
					// method: 'get',
					// params: this.$http.adornParams({
					// 	'page': this.page1,
					// 	'limit': this.size1,
					// 	'name': this.nickName2,
					// 	'phone': this.phone1
					// })
			
					url: this.$http.adornUrl('user/selectUserList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page1,
						'limit': this.size1,
						'member': -1,
						'userName': this.nickName2,
						'inviterCode': '',
						'startTime': '',
						'endTime': '',
						'isAuthentication': 3,
						'phone': this.phone1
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
				this.page = 1
				this.tableDataLoading4 = true
				this.userClass()
			},
			// 重置用户列表数据
			userclose() {
				this.phone1 = ''
				this.nickName2 = ''
				this.tableDataLoading4 = true
			
				this.userClass()
			},
			// 确定用户
			confirm(row) {
				this.userIdss = row.userId
				this.nickName1 = row.userName
				// if (this.nickName == '' || this.nickName == null) {
				// 	this.nickName = row.phone
				// }
				this.dialogFormVisible3 = false
			},
			// 详情跳转
			updatesvideo(userId) {
				if(userId){
					this.$router.push({
						path: '/userDetail',
						query: {
							userId: userId
						}
					})
				}
			},
		},
		mounted() {
			this.classSelect()
		}
	}
</script>

<style scoped="scoped">
	.nf-list-page {
		min-width: 0;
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

	.nf-club-logo {
		border-radius: 4px;
		object-fit: cover;
	}
</style>