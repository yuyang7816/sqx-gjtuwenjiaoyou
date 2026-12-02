<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">电子围栏</span>
			<h2 class="nf-page-hero__title">电子围栏管理</h2>
			<p class="nf-page-hero__desc">管理电子围栏区域，支持按地址名称筛选，配置集合点、区域经纬度、保护人与启用状态</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="selectT">
				<el-form-item label="地址名称">
					<el-input class="nf-filter-input nf-filter-input--wide" @keydown.enter.native="selectT"
						placeholder="请输入地址名称" v-model="remarksT" clearable>
					</el-input>
				</el-form-item>
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-search" @click="selectT">查询</el-button>
					<el-button size="mini" type="primary" plain icon="el-icon-plus"
						:disabled="!isAuth('prohibitedAreas:add')" @click="selectAdd()">添加</el-button>
				</el-form-item>
			</el-form>
		</div>

		<el-tabs v-model="activeName" @tab-click="handleClick" class="nf-tabs-bar">
			<el-tab-pane label="围栏管理" name="first">
				<div class="nf-table-card">
					<el-table v-loading="tableDataLoading" :data="tableData.records">
						<el-table-column fixed prop="areaId" label="编号" width="80">
						</el-table-column>
						<el-table-column fixed prop="addressName" label="地址名称" width="160">
						</el-table-column>
						<el-table-column prop="userEntityList" label="区域保护人" width="160">
							<template slot-scope="scope">
								<div>
									<div v-if="scope.row.userEntityList">
										<span v-for="(item,index) in scope.row.userEntityList" :key="index">
											<span class="nf-text-accent nf-text-link"
												@click="updatesvideo(item.userId)">{{item.userName?item.userName:'未绑定'}}</span>; &nbsp;</span>
									</div>
									<el-button size="mini" type="primary" plain icon="el-icon-edit"
										@click="userAdd(scope.row)" :disabled="!isAuth('prohibitedAreas:update')">修改
									</el-button>
								</div>
							</template>
						</el-table-column>
						<el-table-column prop="remarks" label="集合点地址" width="200">
							<template slot-scope="scope">
								<div>
									<div>{{scope.row.province}}{{scope.row.city}}{{scope.row.district}}{{scope.row.address}}</div>
								</div>
							</template>
						</el-table-column>
						<el-table-column prop="remarks" label="集合点地址经纬度" width="200">
							<template slot-scope="scope">
								<div>
									<div>经度：{{scope.row.longitude}}</div>
									<div>纬度：{{scope.row.latitude}}</div>
								</div>
							</template>
						</el-table-column>
						<el-table-column prop="remarks" label="备注">
						</el-table-column>
						<el-table-column prop="points" label="区域经纬度" width="400">
							<template slot-scope="scope">
								<el-popover placement="top-start" title="" trigger="hover">
									<div class="nf-points-ref" slot="reference">
										<div v-for="(item,index) in scope.row.points" :key="index">纬度：{{item.lat}}
											经度：{{item.lng}}</div>
									</div>
									<div class="nf-points-popover">
										<div v-for="(item,index) in scope.row.points" :key="index">纬度：{{item.lat}}
											经度：{{item.lng}}</div>
									</div>
								</el-popover>
							</template>
						</el-table-column>
						<el-table-column prop="createTime" label="创建时间" width="160"></el-table-column>
						<el-table-column prop="isEnable" label="状态" width="80" fixed='right'>
							<template slot-scope="scope">
								<el-switch v-model="scope.row.isEnable" @change="changeT(scope.row)" :active-value="openValue"
									:inactive-value="closeValue" active-color="#13ce66" inactive-color="#ff4949">
								</el-switch>
								<div v-if="scope.row.isEnable==1" class="nf-status-on">启用</div>
								<div v-else class="nf-status-off">不启用</div>
							</template>
						</el-table-column>
						<el-table-column prop="isEnable" label="操作" width="160" fixed='right'>
							<template slot-scope="scope">
								<el-button size="mini" plain type="primary" icon="el-icon-location-outline"
									@click="selectWl(scope.row)">围栏地图
								</el-button>
								<el-button size="mini" type="primary" icon="el-icon-edit"
									@click="selectAdd(scope.row)" :disabled="!isAuth('prohibitedAreas:update')">修改
								</el-button>
								<el-button size="mini" type="warning" icon="el-icon-delete"
									@click="selectDel(scope.row)" :disabled="!isAuth('prohibitedAreas:delete')">删除
								</el-button>
							</template>
						</el-table-column>
					</el-table>
					<div class="nf-pagination-wrap">
						<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
							:page-sizes="[10, 20, 30, 40]" :page-size="limit" :current-page="page"
							layout="total,sizes, prev, pager, next,jumper" :total="tableData.total">
						</el-pagination>
					</div>
				</div>
			</el-tab-pane>
		</el-tabs>

		<!-- 添加、修改活动 弹框 -->
		<el-dialog :title="renwuTitles" customClass="customWidth" :visible.sync="dialogFormVisible" center>
			<div class="nf-dialog-row">
				<span class="nf-dialog-label">地址名称：</span>
				<el-input v-model="addressName" class="nf-dialog-input" placeholder="请输入地址名称"></el-input>
			</div>
			<div class="nf-dialog-row">
				<span class="nf-dialog-label">是否启用：</span>
				<el-radio-group v-model="isEnable">
					<el-radio :label="0">否</el-radio>
					<el-radio :label="1">是</el-radio>
				</el-radio-group>
			</div>
			<div class="nf-dialog-row">
				<span class="nf-dialog-label">备注：</span>
				<el-input class="nf-dialog-input" v-model="remarks" type="textarea" :rows="2" placeholder="请输入备注"></el-input>
			</div>
			<div class="nf-dialog-row">
				<span class="nf-dialog-label">集合点地区：</span>
				<el-cascader class="nf-dialog-input" size="large" :options="options" ref="cascaderAddr" v-model="storeAddress"
					:placeholder="storeAddre" @change="handleChange55" :value="storeAddre">
				</el-cascader>
			</div>
			<div class="nf-dialog-row">
				<span class="nf-dialog-label">详细地址：</span>
				<el-input v-model="address" @keydown.enter.native="select" type="text" class="nf-dialog-input"
					placeholder="请输入详细地址">
				</el-input>
			</div>
			<div class="nf-dialog-row">
				<span class="nf-dialog-label">纬度：</span>
				<el-input v-model="latitude" class="nf-dialog-input" disabled placeholder="请输入纬度"></el-input>
			</div>
			<div class="nf-dialog-row">
				<span class="nf-dialog-label">经度：</span>
				<el-input v-model="longitude" class="nf-dialog-input" disabled placeholder="请输入经度"></el-input>
			</div>
			<div>
				<div id="container1" class="nf-map-container"></div>
			</div>
			<div slot="footer" class="dialog-footer nf-dialog-footer">
				<el-button @click="dialogFormVisible=false">取 消</el-button>
				<el-button type="primary" @click="addmissionNoticeTo()">确 定</el-button>
			</div>
		</el-dialog>
		<!-- 区域保护人 -->
		<el-dialog title="区域保护人" :visible.sync="dialogFormVisible2" center width="70%">
			<div class="nf-dialog-row nf-dialog-row--left">
				<span class="nf-dialog-label">选择用户：</span>
				<el-tag :key="tag" v-for="(tag,j) in userNameList" closable :disable-transitions="false"
					@close="couponIdClose1(j)">
					{{tag}}
				</el-tag>
				<el-button class="button-new-tag" size="small" @click="userselect()">添加</el-button>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible2 = false">取 消</el-button>
				<el-button type="primary" @click="songNoticeTo()">确 定</el-button>
			</div>
		</el-dialog>
		<!-- 用户列表 -->
		<el-dialog title="用户列表" :visible.sync="dialogFormVisible3" center width="70%">
			<div class="nf-user-filter">
				<el-input class="nf-filter-input" @keydown.enter.native="userclick" clearable placeholder="请输入手机号"
					v-model="phone1"></el-input>
				<el-input class="nf-filter-input" @keydown.enter.native="userclick" clearable placeholder="请输入昵称"
					v-model="nickName2"></el-input>
				<el-button size="mini" type="primary" icon="el-icon-search" @click="userclick">
					查询
				</el-button>
				<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="userclose">
					重置
				</el-button>
			</div>
			<el-table width="780px" v-loading="tableDataLoading4" :data="userIds.list">
				<el-table-column prop="userId" width="80" label="编号">
				</el-table-column>
				<el-table-column prop="nickName" label="昵称">
					<template slot-scope="scope">
						<span class="nf-text-danger">{{scope.row.userName ? scope.row.userName : '未设置'}}</span>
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
			<div class="nf-pagination-wrap">
				<el-pagination @size-change="handleSizeChange2" @current-change="handleCurrentChange2"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="size1" :current-page="page1"
					layout="total,sizes, prev, pager, next,jumper" :total="userIds.totalCount">
				</el-pagination>
			</div>
		</el-dialog>
	</div>
</template>
<script>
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
		data() {
			return {
				openValue: 1,
				closeValue: 0,
				page: 1,
				limit: 10,
				activeName: 'first',
				tableDataLoading: true,
				tableData: {},
				
				dialogFormVisible:false,
				renwuTitles:'',
				areaId:'',
				addressName:'',
				isEnable:'',
				remarks:'',
				province: '', //省
				city: '', //市
				district: '', //区
				address: '', //详细地址
				latitude: '', //纬度
				longitude: '', //经度
				options: regionData,
				storeAddress: [],
				storeAddre: '请选择城市',
				
				dialogFormVisible2:false,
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
				userIdList: [],
				userNameList: [],
				remarksT:'',
				


			}
		},
		methods: {

			// tabs切换
			handleClick(tab, event) {
				if (tab._props.label == '围栏管理') {
					this.page = 1
					this.limit = 10
					this.dataSelect()
				}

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
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val
				this.dataSelect()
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
			// 围栏地图
			selectWl(row){
				if (row) {
					this.$router.push({
						path: '/riderSchedulingFw',
						query: {
							contexts: JSON.stringify(row)
						}
					})
				} else {
					
					this.$router.push({
						path: '/riderSchedulingFw',
						query: {}
					})
				}
			},
			// 添加、修改弹框
			selectAdd(row) {
				if(row){
					this.renwuTitles = '修改'
					this.areaId = row.areaId
					this.addressName = row.addressName
					this.isEnable = row.isEnable
					this.remarks = row.remarks
					this.province = row.province
					this.city = row.city
					this.district = row.district
					this.address = row.address
					this.latitude = row.latitude
					this.longitude = row.longitude
					this.storeAddress = []
					this.storeAddre = this.province+'/'+this.city+'/'+this.district
					
					
					this.getMyLocation()
				}else{
					this.renwuTitles = '添加'
					this.areaId = ''
					this.addressName = ''
					this.isEnable = ''
					this.remarks = ''
					this.province = ''
					this.city = ''
					this.district = ''
					this.address = ''
					this.latitude = ''
					this.longitude = ''
					this.storeAddress = []
					this.storeAddre = '请选择城市'
					
					// 定位当前城市
					let data = {
						key: "ZBABZ-ZWECU-UQTVV-4LYDR-COK3F-5SF75", //申请的密钥
						output: "jsonp",
					};
					let url = "https://apis.map.qq.com/ws/location/v1/ip"
					this.$jsonp(url, data).then(res => {
						console.log('获取Ip定位成功----',res.result)
						this.longitude = res.result.location.lng
						this.latitude = res.result.location.lat
						this.province = res.result.ad_info.province
						this.city = res.result.ad_info.city
						this.district = res.result.ad_info.district
					
					}).catch(err => {
						this.$toast('获取Ip定位失败--', err.message)
					})
					this.getMyLocation()
				}
				this.dialogFormVisible = true
				
				
			},
			// 添加、修改
			addmissionNoticeTo(){
					if (this.addressName =='') {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '请输入地址名称',
							type: 'warning'
						});
						return
					}
					if (this.isEnable ==='') {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '请选择状态',
							type: 'warning'
						});
						return
					}
					if (this.remarks =='') {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '请输入备注',
							type: 'warning'
						});
						return
					}
					if (this.province ==''||this.city ==''||this.district =='') {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '请选择集合点地区',
							type: 'warning'
						});
						return
					}
					if (this.address =='') {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '请输入集合点详细地址',
							type: 'warning'
						});
						return
					}
					if (this.latitude ==''&&this.longitude =='') {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '经度或纬度不能为空',
							type: 'warning'
						});
						return
					}
					this.$http({
						url: this.$http.adornUrl('admin/banArea/saveBanArea'),
						method: 'post',
						// params: this.$http.adornParams({
						data: this.$http.adornData({
							// 'points': this.points,
							'isEnable': this.isEnable,
							'remarks': this.remarks,
							'areaId': this.areaId,
							'addressName': this.addressName,
							'province': this.province,
							'city': this.city,
							'district': this.district,
							'address': this.address,
							'latitude': this.latitude,
							'longitude': this.longitude,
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
			// 查询资源列表
			selectT() {
				this.page = 1
				this.limit = 10
				this.dataSelect()
			},
			// 获取数据列表
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('admin/banArea/getBanAreaList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'addressName': this.remarksT
					})
				}).then(({
					data
				}) => {
					if (data && data.code === 0) {
						this.tableDataLoading = false
						let returnData = data.data
						this.tableData = returnData
					}
				})
			},

			// 删除
			selectDel(row) {
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('admin/banArea/deleteArea'),
						method: 'get',
						params: this.$http.adornParams({
							'areaId': row.areaId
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
							this.$notify({
								title: '提示',
								duration: 1800,
								message: data.msg,
								type: 'warning'
							})
						}
					})
				}).catch(() => {})
			},
			// 状态
			changeT(row) {
				this.$http({
					url: this.$http.adornUrl('admin/banArea/saveBanArea'),
					method: 'post',
					data: this.$http.adornData({
						'areaId': row.areaId,
						'points': row.points,
						'isEnable': row.isEnable,
						'remarks': row.remarks,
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
			// 获取省市区
			handleChange55(value) {
				value = this.$refs['cascaderAddr'].currentLabels
				this.province = value[0]
				this.city = value[1]
				this.district = value[2]
				if (this.city == '市辖区') {
					this.city = this.province
				}
				console.log(this.$refs['cascaderAddr'].currentLabels)
			},
			//定位获得当前位置信息
			getMyLocation() {
				var geolocation = new qq.maps.Geolocation("PHPBZ-TTJCD-7V34L-HTOWA-U5Q2E-ARBT2", "省钱兄活动报名");
				geolocation.getIpLocation(this.showPosition, this.showErr);
				// geolocation.getLocation(this.showPosition, this.showErr);//或者用getLocation精确度比较高
			},
			showPosition(position) {
				console.log(position);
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
						.latLng.getLng() + '&key=PHPBZ-TTJCD-7V34L-HTOWA-U5Q2E-ARBT2&get_poi=1&output=jsonp', {
							myCustomUrlParam: 'veryNice'
						}).then(response => {
						console.log('response', response, response.result.address_component.city)
						that.address = response.result.formatted_addresses.recommend
						that.city = response.result.address_component.city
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
					if (!marker) {
						marker = new qq.maps.Marker({
							map: map,
							position: event.latLng
						});
					} else {
						marker.setPosition(event.latLng)
					}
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
				console.log('-----------------', that.city, )
			},
			// 地图定位
			select() {
				console.log(this.city, )
				var add = this.province + this.city + this.district + this.address
				let that = this
				jsonp('https://apis.map.qq.com/ws/geocoder/v1/?address==' + add +
					'&key=PHPBZ-TTJCD-7V34L-HTOWA-U5Q2E-ARBT2&get_poi=1&output=jsonp', {
						myCustomUrlParam: 'veryNice'
					}).then(response => {
					// handle success
					if (response.message == '查询无结果') {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '详细地址输入有误，请重新输入',
							type: 'warning'
						});
						return
					}
					console.log('response', response)
					that.longitude = response.result.location.lng; // 经度
					that.latitude = response.result.location.lat; // 纬度
					that.city = response.result.address_components.city;
					// that.address = response.result.address_components.province + response.result.address_components
					// 	.city + response.result.address_components.district + response.result.title
					that.setMap()
				}).catch(error => {}).then(() => {});
			},
			// 添加保护人弹框
			userAdd(row){
				this.userIdList = []
				this.userNameList = []
				this.areaId = row.areaId
				if(row.userEntityList&&row.userEntityList.length>0){
					for(var i in row.userEntityList){
						this.userIdList.push(row.userEntityList[i].userId)
						this.userNameList.push(row.userEntityList[i].userName)
					}
				}
				this.dialogFormVisible2 = true
			},
			// 获取用户列表弹框
			userselect() {
				this.page1 = 1
				this.phone1 = ''
				this.nickName2 = ''
				this.dialogFormVisible3 = true
				
				this.userClass()
			},
			// 获取用户列表
			userClass() {
				this.tableDataLoading4 = true
				this.$http({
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
				this.page1 = 1
				this.tableDataLoading4 = true
				this.userClass()
			},
			// 重置用户列表数据
			userclose() {
				this.page1 = 1
				this.phone1 = ''
				this.nickName2 = ''
				this.tableDataLoading4 = true
				this.userClass()
			},
			// 确定用户
			confirm(row) {
				this.userIdList.push(row.userId)
				this.userNameList.push(row.userName)
				this.dialogFormVisible3 = false
			},
			// 删除用户
			couponIdClose1(index) {
				console.log('index', index, 'ietm', this.userIdList.length)
				this.userIdList.splice(index, 1)
				this.userNameList.splice(index, 1)
			},
			// 确认添加
			songNoticeTo(){
				// if (this.userIdList.length ==0) {
				// 	this.$message({
				// 		title: '提示',
				// 		type: 'error',
				// 		duration: 1800,
				// 		message: '请选择用户',
				// 		type: 'warning'
				// 	});
				// 	return
				// }
				this.$http({
					url: this.$http.adornUrl('admin/banArea/saveBanArea'),
					method: 'post',
					// params: this.$http.adornParams({
					data: this.$http.adornData({
						// 'points': this.points,
						'protectUserIds': this.userIdList.toString(),
						'areaId': this.areaId,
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
								this.dialogFormVisible2 = false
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
			}
		},
		mounted() {
			this.dataSelect()
		}
	}
</script>

<style scoped="scoped">
	.nf-list-page {
		min-width: 0;
	}

	.nf-filter-input,
	.nf-filter-select {
		width: 150px;
	}

	.nf-filter-input--wide {
		width: 200px;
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

	.nf-text-accent {
		color: var(--nf-brand, #ff56b6);
	}

	.nf-text-link {
		cursor: pointer;
	}

	.nf-text-danger {
		color: #f56c6c;
	}

	.nf-status-on {
		color: #13ce66;
	}

	.nf-status-off {
		color: #ff4949;
	}

	.nf-points-ref {
		display: -webkit-box;
		-webkit-box-orient: vertical;
		-webkit-line-clamp: 3;
		overflow: hidden;
		max-height: 80px;
	}

	.nf-points-popover {
		width: 400px;
		height: auto;
		word-break: break-all;
		max-height: 500px;
		overflow: auto;
	}

	.nf-dialog-row {
		margin-bottom: 10px;
	}

	.nf-dialog-row--left {
		margin: 10px;
	}

	.nf-dialog-label {
		width: 200px;
		display: inline-block;
		text-align: right;
	}

	.nf-dialog-input {
		width: 50%;
	}

	.nf-dialog-footer {
		margin-top: 30px;
		text-align: center;
	}

	.nf-map-container {
		width: 80%;
		height: 500px;
		margin-left: 10%;
	}

	.nf-user-filter {
		margin: 5px;
		display: flex;
		flex-wrap: wrap;
		align-items: center;
		gap: 8px;
	}
</style>

<style>
	.customWidth {
		width: 80% !important;
	}
</style>
