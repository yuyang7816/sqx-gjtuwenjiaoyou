<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">交友管理</span>
			<h2 class="nf-page-hero__title">达人认证</h2>
			<p class="nf-page-hero__desc">审核达人认证申请，支持按认证状态、昵称、姓名、订单号、身份证号、类型与支付状态筛选，可拒绝、通过、修改与删除</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
				<el-form-item label="状态">
					<el-select v-model="statusT" class="nf-filter-select" @change="select()">
						<el-option v-for="item in statesnum" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="用户昵称">
					<el-input v-model="userName" class="nf-filter-input" placeholder="请输入用户昵称"
						@keydown.enter.native="select">
					</el-input>
				</el-form-item>
				<el-form-item label="真实姓名">
					<el-input v-model="realNameT" class="nf-filter-input" placeholder="请输入真实姓名"
						@keydown.enter.native="select">
					</el-input>
				</el-form-item>
				<el-form-item label="支付订单号">
					<el-input v-model="orderIdT" class="nf-filter-input" placeholder="请输入支付订单号"
						@keydown.enter.native="select">
					</el-input>
				</el-form-item>
				<el-form-item label="身份证号">
					<el-input v-model="idCardT" class="nf-filter-input" placeholder="请输入身份证号"
						@keydown.enter.native="select">
					</el-input>
				</el-form-item>
				<el-form-item label="类型">
					<el-select v-model="typeT" placeholder="请选择类型" class="nf-filter-select" @change="select()">
						<el-option v-for="item in typeList" :key="item.id" :label="item.typeName" :value="item.typeName">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="支付状态">
					<el-select v-model="classifyT" placeholder="请选择支付状态" class="nf-filter-select" @change="select()">
						<el-option v-for="item in classifyList" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-search" @click="select">查询</el-button>
					<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans">重置</el-button>
				</el-form-item>
			</el-form>
		</div>

		<div class="nf-table-card">
		<el-table v-loading="tableDataLoading" :data="tableData.list">
			<!-- @selection-change="changeFun" <el-table-column type="selection" fixed>
			</el-table-column> -->
      <el-table-column prop="id" label="ID" width="80" fixed="left">
        <template slot-scope="scope">
          {{scope.$index+1}}
        </template>
      </el-table-column>
			<el-table-column prop="id" label="ID" width="160">
			</el-table-column>
			<el-table-column prop="typeName" label="类型" width="80">
			</el-table-column>
			<el-table-column prop="name" label="用户昵称" width="100"  fixed="left">
				<template slot-scope="scope">
					<span class="nf-link-name" @click="updates(scope.row)">
						{{scope.row.userName ? scope.row.userName : '未绑定'}}
					</span>
				</template>
			</el-table-column>
			<el-table-column prop="realName" label="真实姓名" width="100" fixed="left">
				<template slot-scope="scope">
					<span class="nf-link-name"
						@click="updates(scope.row)">{{scope.row.realName ? scope.row.realName : '未绑定'}}</span>
				</template>
			</el-table-column>
			<el-table-column prop="applyNo" label="订单号" width="150">
			</el-table-column>
			<el-table-column prop="idCard" label="身份证号码" width="200">
			</el-table-column>
			<el-table-column prop="cardFront" label="身份证正面" width="150">
				<template slot-scope="scope">
					<div v-if="scope.row.cardFront == null || scope.row.cardFront == ''">
						暂无图片
					</div>
					<div v-if="scope.row.cardFront" style="display:flex;flex-wrap: wrap;">
						<el-popover placement="top-start" title="" trigger="hover">
							<img style="width: 50px; height: 50px" :src="scope.row.cardFront" alt="" slot="reference">
							<img style="width: 200px; height: 200px" :src="scope.row.cardFront" alt="">
						</el-popover>
					</div>
				</template>
			</el-table-column>
			<el-table-column prop="cardBack" label="身份证反面" width="150">
				<template slot-scope="scope">
					<div v-if="scope.row.cardBack == null || scope.row.cardBack == ''">
						暂无图片
					</div>
					<div v-if="scope.row.cardBack" style="display:flex;flex-wrap: wrap;">
						<el-popover placement="top-start" title="" trigger="hover">
							<img style="width: 50px; height: 50px" :src="scope.row.cardBack" alt="" slot="reference">
							<img style="width: 200px; height: 200px" :src="scope.row.cardBack" alt="">
						</el-popover>
					</div>
				</template>
			</el-table-column>
			<el-table-column prop="qualificationUrl" label="资质证明" width="400">
				<template slot-scope="scope">
					<div v-if="scope.row.qualificationUrl == null || scope.row.qualificationUrl == ''">
						暂无图片
					</div>
					<div v-if="scope.row.qualificationUrl" style="display:flex;flex-wrap: wrap;">
						<div v-for="(item,index) in scope.row.qualificationUrl.split(',')">
							<el-popover placement="top-start" title="" trigger="hover">
								<img style="width: 50px; height: 50px;margin: 3px;" :src="item" alt="" slot="reference">
								<img style="width: 200px; height: auto" :src="item" alt="">
							</el-popover>
						</div>

					</div>
				</template>
			</el-table-column>
			<el-table-column prop="remark" label="审核内容" width="160">
			</el-table-column>
			<el-table-column prop="createTime" label="创建时间" width="160">
			</el-table-column>
			<el-table-column fixed='right' prop="payStatus" label="支付状态" width="100">
				<template slot-scope="scope">
					<span v-if="scope.row.payStatus == 0" class="nf-status nf-status--pending">待支付</span>
					<span v-if="scope.row.payStatus == 1" class="nf-status nf-status--pass">支付成功</span>
					<span v-if="scope.row.payStatus == 2" class="nf-status nf-status--reject">支付失败</span>
				</template>
			</el-table-column>
      <el-table-column fixed='right' prop="certificationStatus" label="认证状态" width="100">
      	<template slot-scope="scope">
      		<span v-if="scope.row.certificationStatus == 0" class="nf-status nf-status--pending">待审核</span>
      		<span v-if="scope.row.certificationStatus == 1" class="nf-status nf-status--pass">审核成功</span>
      		<span v-if="scope.row.certificationStatus == 2" class="nf-status nf-status--reject">已拒绝</span>
      	</template>
      </el-table-column>
			<el-table-column fixed='right' label="操作" width="160">
				<template slot-scope="scope">
					<el-button size="mini" type="primary" :disabled="scope.row.certificationStatus != 0 || !isAuth('autonymDr:shenhe')||scope.row.payStatus != 1"
						@click="refuseClick(scope.row)" style="margin: 3px;">
						拒绝
					</el-button>
					<el-button size="mini" type="primary" :disabled="scope.row.certificationStatus != 0 || !isAuth('autonymDr:shenhe')||scope.row.payStatus != 1"
						@click="passClicks(scope.row)" style="margin: 3px;">通过
					</el-button>
					<el-button size="mini" type="warning" :disabled="!isAuth('autonymDr:update')"
						@click="updateClicks(scope.row)" style="margin: 3px;">修改
					</el-button>
					<el-button size="mini" type="danger" :disabled="!isAuth('autonymDr:delete')"
						@click="deleteClicks(scope.row)" style="margin: 3px;">删除
					</el-button>
				</template>
			</el-table-column>
		</el-table>
		<div class="nf-pagination-wrap">
			<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
				:page-sizes="[5,10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
				layout="total,sizes, prev, pager, next,jumper" :total="tableData.total">
			</el-pagination>
		</div>
		</div>
		<!-- 任务拒绝弹框 -->
		<el-dialog title="审核拒绝" :visible.sync="dialogFormVisible" center>
			<div style="margin-bottom: 10px;">
				<span
					style="width: 200px;display: inline-block;text-align: right;position: relative;top: -70px;">拒绝理由：</span>
				<el-input style="width:50%;" v-model="content" type="textarea" :rows="4" placeholder="请输入拒绝理由">
				</el-input>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible = false">取 消</el-button>
				<el-button type="primary" @click="refuseto()">确 定</el-button>
			</div>
		</el-dialog>
		<el-dialog title="修改认证信息" :visible.sync="dialogFormVisibleR" center>

			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">认证类型：</span>
				<el-select v-model="typeId" style="width:50%;">
					<el-option v-for="item in typeList" :key="item.id" :label="item.typeName" :value="item.id">
					</el-option>
				</el-select>&nbsp;&nbsp;
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">姓名：</span>
				<el-input style="width:50%;" v-model="name" type="text" placeholder="请输入姓名"></el-input>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">身份证号：</span>
				<el-input style="width:50%;" v-model="idNumber" type="text" placeholder="请输入身份证号"></el-input>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">身份证正面图：</span>
				<div style="display: inline-block;">
					<el-upload class="avatar-uploader" v-model="front"
						:action="$http.adornUrlUp('alioss/upload')" :show-file-list="false"
						:on-success="handleAvatarSuccess1">
						<img v-if="front" :src="front" class="avatar"
							style="width: 148px;height: 148px;" />
						<i v-else class="el-icon-plus avatar-uploader-icon" style="font-size: 28px;color: #8c939d"></i>
					</el-upload>
				</div>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">身份证反面图：</span>
				<div style="display: inline-block;">
					<el-upload class="avatar-uploader" v-model="back"
						:action="$http.adornUrlUp('alioss/upload')" :show-file-list="false"
						:on-success="handleAvatarSuccess2">
						<img v-if="back" :src="back" class="avatar"
							style="width: 148px;height: 148px;" />
						<i v-else class="el-icon-plus avatar-uploader-icon" style="font-size: 28px;color: #8c939d"></i>
					</el-upload>
				</div>
			</div>
			<div style="margin-bottom: 10px;display:flex;flex-direction: row;flex-wrap: wrap;">
				<span style="width: 200px;display: inline-block;text-align: right;">技能图：</span>
				<div class="imgs" v-for="(item,index) in qualificationUrl" :key="index">
					<img width="100%" class="images" height="100%" :src="item" alt="">
					<span class="dels">
						<i class="el-icon-delete" @click="clear1(index)"></i>
					</span>
				</div>
				<div class="imgs" style="">
					<el-upload :action="$http.adornUrlUp('alioss/upload')"
						list-type="picture-card" :show-file-list="false" :on-success="handleUploadSuccess3"
						:on-progress="onprogress1">
						<el-progress v-if="percentage1>0 && percentage1<100" type="circle"
							:percentage="percentage1"></el-progress>
						<i v-else class="el-icon-plus"></i>
					</el-upload>
				</div>
			</div>
			<!-- <div style="margin-bottom: 10px;display:flex;flex-direction: row;flex-wrap: wrap;">
				<span style="width: 200px;display: inline-block;text-align: right;">生活照：</span>
				<div class="imgs" v-for="(item,index) in lifePhoto" :key="index">
					<img width="100%" class="images" height="100%" :src="item" alt="">
					<span class="dels">
						<i class="el-icon-delete" @click="clear2(index)"></i>
					</span>
				</div>
				<div class="imgs" style="">
					<el-upload :action="$http.adornUrlUp('alioss/upload')"
						list-type="picture-card" :show-file-list="false" :on-success="handleUploadSuccess4"
						:on-progress="onprogress2">
						<el-progress v-if="percentage2>0 && percentage2<100" type="circle"
							:percentage="percentage2"></el-progress>
						<i v-else class="el-icon-plus"></i>
					</el-upload>
				</div>
			</div> -->
			<!-- <div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">城市：</span>
				<el-cascader style="width:50%" size="large" :options="options"
					ref="cascaderAddr" v-model="storeAddress" :placeholder="storeAddre"
					@change="handleChange55" :value="storeAddre">
				</el-cascader>
			</div> -->

			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisibleR = false">取 消</el-button>
				<el-button type="primary" @click="refusetoUp()">确 定</el-button>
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
	export default {
		data() {
			return {
				limit: 10,
				page: 1,
				content: '',
				status: '',
        statusT:'',
				statesnum: [{
						value: '',
						label: '全部'
					},
					{
						value: 0,
						label: '待审核'
					}, {
						value: 1,
						label: '审核成功'
					}, {
						value: 2,
						label: '拒绝'
					}
				],
				userName: '',
				activeName: 'first',
				tableDataLoading: false,
				dialogFormVisible: false,
				tableData: {},
				checkBoxData: [], //多选框选择的值
				// 修改信息
				birth:'',
				classifyIds:'',
				phone: '',
				name: '',
				sex:'',
				idNumber: '',
				front: '',
				back: '',
				avatar:'',
				details:'',
				userId: '',
				dialogFormVisibleR: false,
				userIds:'',
				percentage1: 0,
				percentage2:0,
				qualificationUrl:[],
				lifePhoto:[],
				info: {
					stockDate: this.getNowTime(), //日期
				},
				province: '',
				city: '',
				district: '',
				options: regionData,
				storeAddress: [],
				storeAddre: '请选择城市',
        typeId:'',
        typeList:[],
        userNameT:'',
        orderIdT:'',
        realNameT:'',
        idCardT:'',
        typeT:'',
        classifyT:'',
        classifyList: [{
        		label: '全部',
        		value: ''
        	},
        	{
        		label: '待支付',
        		value: 0
        	},
        	{
        		label: '支付成功',
        		value:1
        	},
        	{
        		label: '支付失败',
        		value: 2
        	},

        ],
			}
		},
		methods: {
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
			// 多选
			changeFun(val) {
				this.checkBoxData = val;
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
				this.limit = val;
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val;
				this.dataSelect()
			},
			//任务通过
			passClick(id) {
				this.status = 1
				this.content = '同意'
				var ids = id ? [id] : this.checkBoxData.map(item => {
					return item.id
				})
				this.$http({
					url: this.$http.adornUrl(
						`student/auditStudentAuthentication/${ids}/${this.status}/${this.content}`),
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
								this.content = ''
								this.status = ''
								this.dataSelect()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'error',
							duration: 1500,
							onClose: () => {
								this.content = ''
								this.status = ''
								this.dataSelect()
							}
						})
					}
				})
			},
			//单条任务通过
			passClicks(row) {
				this.status = 1
				this.content = '同意'
				this.$http({
					url: this.$http.adornUrl('talentApply/checkApply'),
					method: 'post',
					data: this.$http.adornData({
						'status': 1,
						'applyId': row.id,
						'remark':this.content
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
								this.content = ''
								this.status = ''
								this.dataSelect()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'error',
							duration: 1500,
							onClose: () => {
								this.content = ''
								this.status = ''
								this.dataSelect()
							}
						})
					}

				})
			},
			//任务拒绝
			refuseClick(rows) {
				this.status = 2
				this.helpTakeId = rows.id
				this.content = ''
				this.dialogFormVisible = true
			},
			refuseto() {
				if (this.content == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入拒绝理由',
						type: 'warning'
					});
					return
				}
				this.$http({
					url: this.$http.adornUrl(`talentApply/checkApply`),
					method: 'post',
					data: this.$http.adornData({
						'status': this.status,
						'applyId': this.helpTakeId,
						'remark':this.content
					})
				}).then(({
					data
				}) => {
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
				})
			},
			// 查询
			select() {
				this.page = 1
				this.limit = 10
				this.dataSelect()
			},
			// 重置
			cleans() {
				this.page = 1
				this.statusT = ''
				this.userName = ''
        this.orderIdT = ''
        this.realNameT = ''
        this.idCardT = ''
        this.typeT = ''
        this.classifyT = ''
				this.dataSelect()
			},
			// 获取派单数据列表
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('talentApply/page'),
					method: 'post',
          data: this.$http.adornData({
					// params: this.$http.adornParams({
						'pageNum': this.page,
						'pageSize': this.limit,
						'certificationStatus': this.statusT,
						'realName': this.realNameT,
            'typeName':this.typeT,
            'userName':this.userName,
            'applyNo':this.orderIdT,
            'idCard':this.idCardT,
            'payStatus':this.classifyT,

					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.tableData = returnData
				})
			},
			// 删除认证
			deleteClicks(row){
				this.$confirm(`确定要删除此条信息?删除后无法恢复！`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('talentApply/del/'+row.id),
						method: 'get',
						params: this.$http.adornParams({
							// 'id':row.id
						})
					}).then(({
						data
					}) => {
						if(data.code==0){
							this.$message({
								message: '删除成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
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
				}).catch(() => {})
			},
			// 修改弹框
			updateClicks(row){
				this.ids = row.id
				this.typeId = row.typeId
				this.name = row.realName
				this.idNumber = row.idCard
				this.front = row.cardFront
				this.back = row.cardBack
        this.qualificationUrl = row.qualificationUrl.split(',')
				this.userId = row.userId
				this.dialogFormVisibleR = true
			},
			// 确认修改
			refusetoUp() {

				this.$http({
					url: this.$http.adornUrl('talentApply/edit'),
					method: 'post',
					data: this.$http.adornData({
						'userId': this.userId,
						'typeId': this.typeId,
						'realName': this.name,
						'qualificationUrl':this.qualificationUrl.toString(),
						'idCard': this.idNumber,
						'cardFront': this.front,
						'cardBack': this.back,
						'id':this.ids,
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
			handleAvatarSuccess5(file, fileList) {
				this.avatar = file.data
			},
			handleUploadSuccess3(file, fileList) {
				this.qualificationUrl.push(file.data)
				console.log('this.contentImg', this.qualificationUrl)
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
				this.qualificationUrl.splice(index, 1);
			},
			clear2(index) {
				this.lifePhoto.splice(index, 1);
			},
			// 获取省市区
			handleChange55(value) {

				console.log(this.$refs['cascaderAddr'].currentLabels)
				// value = this.$refs['cascaderAddr'].currentLabels    currentValue
				var value1 = this.$refs['cascaderAddr'].currentLabels
				if (value1) {
					var val2 = value1
					console.log('val2', val2)
					this.province = val2[0]
					this.city = val2[1]
					this.district = val2[2]
					// this.form.city = value[1]
					if (this.city == '市辖区') {
						this.city = this.province
					}
				}

			},
      // 认证类型
      dataSelectType() {
      	this.$http({
      		url: this.$http.adornUrl('talentType/queryAll '),
      		method: 'get',
          data: this.$http.adornData({
      		})
      	}).then(({
      		data
      	}) => {
      		if (data && data.code === 0) {
      			let returnData = data.data;
      			this.typeList = returnData;
      		}

      	})
      },
      dataSelect1() {
        if(this.$route.query.status==0){
          this.statusT = Number(this.$route.query.status)
          this.classifyT = 1
        }else{
          this.statusT = ''
          this.classifyT = ''
        }
        this.dataSelect()
        this.dataSelectType()
      },
		},
		mounted() {
      if(this.$route.query.status==0){
        this.statusT = Number(this.$route.query.status)
        this.classifyT = 1
      }else{
        this.statusT = ''
        this.classifyT = ''
      }
			this.dataSelect()
      this.dataSelectType()
		},
    watch: {
      '$route': 'dataSelect1'
    }
	};
</script>

<style scoped="scoped">
	.nf-list-page {
		min-width: 0;
	}

	.nf-filter-input {
		width: 180px;
	}

	.nf-filter-select {
		width: 150px;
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

	.nf-status {
		font-size: 13px;
	}

	.nf-status--pending {
		color: #e6a23c;
	}

	.nf-status--pass {
		color: #67c23a;
	}

	.nf-status--reject {
		color: #f56c6c;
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
</style>
