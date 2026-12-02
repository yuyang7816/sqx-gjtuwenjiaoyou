<template>
	<view>
		<view v-if="formData.status==1" class="text-center padding-top-sm ">{{$t('rz.shz')}}</view>
		<view v-if="formData.status==3" class="padding-lr padding-top-sm ">
			{{$t('dt.refusal')}}：{{formData.auditContent}}
		</view>

		<view class="usermain">

			<view class="padding-lr padding-top  title">{{$t('jy.xxzp')}}</view>
			<view class="flex flex-wrap padding-lr padding-tb-sm">
				<view class="margin-right-sm flex flex-wrap " v-if="userImglist.length>0">
					<view v-for="(item,index) in userImglist" :key="index" style="position: relative;">
						<image :src="item?item:'../../../static/logo.png'" class=""
							style="width: 202rpx;height:202rpx;border-radius: 16rpx;"></image>
						<view style="z-index: 1;position: absolute;top: -15rpx;right: -15rpx;"
							@click="removeImg(index,1)">
							<u-icon name="close-circle-fill" color="#FE6D70" size="50rpx"></u-icon>
						</view>
					</view>
				</view>
				<button @click="uploadImg" v-if="userImglist.length<=8">
					<view class="huibox">
						<u-icon name="plus" size="40" color="#CCCCCC" :bold="true"></u-icon>
					</view>
				</button>
			</view>

		</view>
		<view class="usermain">
			<view class="padding-lr padding-top  title">{{$t('jy.jbxx')}}</view>
			<view class="usermain-item item-padding ">
				<view>
					{{$t('user.nc')}}
					<text class="text-sm margin-left-sm" style="color: #FE6D70;"
						@click="goUserinfo">{{$t('jy.xgxi')}}</text>
				</view>
				<view class="flex-sub">
					<view class="cu-form-group">
						<u--input :placeholder="$t('user.planc')" border="none" disabledColor="#FFFFFF" :disabled="true"
							type="nickname" v-model="formData.userName" inputAlign="right"></u--input>
					</view>
				</view>
			</view>
			<view class="usermain-item item-padding ">
				<view>{{$t('index.age')}}</view>
				<view>
					<view class="cu-form-group">
						<u--input :placeholder="$t('index.plaage')" border="none" disabledColor="#FFFFFF"
							:disabled="true" type="number" v-model="formData.age" inputAlign="right"></u--input>
					</view>
				</view>
			</view>
			<view class="usermain-item item-padding ">
				<view>{{$t('user.sex')}}</view>
				<view>
					<view class="cu-form-group">
						<u-radio-group v-model="formData.sex">
							<u-radio shape="circle" :label="$t('user.man')" :disabled="true" activeColor="#FE6D70 "
								:name="1"></u-radio>
							<u-radio shape="circle" :label="$t('user.woman')" :disabled="true" activeColor="#FE6D70"
								:name="2" :customStyle="{marginLeft: '30rpx'}"></u-radio>
						</u-radio-group>
					</view>
				</view>
			</view>
			<view class="usermain-item item-padding " @click="birthdayShow = true">
				<view>{{$t('user.sr')}}</view>
				<view>
					<view class="cu-form-group">
						<u--input :placeholder="$t('user.plasr')" border="none" disabledColor="#FFFFFF" :disabled="true"
							v-model="formData.birthday" inputAlign="right"></u--input>
						<image src="../../../static/images/my/right.png" style="width: 12rpx;height: 25rpx;"></image>
					</view>

				</view>
			</view>
			<view class="usermain-item item-padding ">
				<view>{{$t('user.height')}}(cm)</view>
				<view>
					<view class="cu-form-group">
						<u--input :placeholder="$t('user.plaheight')" border="none" v-model="formData.height"
							inputAlign="right"></u--input>
					</view>
				</view>
			</view>
			<view class="usermain-item item-padding ">
				<view>{{$t('user.weight')}}(kg)</view>
				<view>
					<view class="cu-form-group">
						<u--input :placeholder="$t('user.plaweight')" border="none" v-model="formData.weight"
							inputAlign="right"></u--input>
					</view>
				</view>
			</view>

			<view class="usermain-item item-padding " @click="xlshow = true">
				<view>{{$t('jy.xl')}}</view>
				<view>
					<view class="cu-form-group">
						<u--input :placeholder="$t('jy.plaxl')" border="none" disabledColor="#FFFFFF" :disabled="true"
							v-model="formData.qualification" inputAlign="right"></u--input>
						<image src="../../../static/images/my/right.png" style="width: 12rpx;height: 25rpx;"></image>
					</view>
				</view>
			</view>
			<view class="usermain-item item-padding ">
				<view>{{$t('pal.zhiye')}}</view>
				<view>
					<view class="cu-form-group">
						<u--input :placeholder="$t('pal.plazhiye')+ '('+$t('jy.xt')+')'" border="none"
							v-model="formData.occupation" inputAlign="right"></u--input>

					</view>
				</view>
			</view>
			<view class="usermain-item item-padding ">
				<view>{{$t('jy.gs')}}</view>
				<view>
					<view class="cu-form-group">
						<u--input :placeholder="$t('jy.plags')+ '('+$t('jy.xt')+')'" border="none"
							v-model="formData.corporation" inputAlign="right"></u--input>
					</view>
				</view>
			</view>
			<view class="usermain-item item-padding " @click="openPickerHome">
				<view>{{$t('pal.jx')}}</view>
				<view>
					<view class="cu-form-group">
						<u--input :placeholder="$t('pal.plajx')" border="none" v-model="home" disabledColor="#FFFFFF"
							:disabled="true" inputAlign="right"></u--input>
						<image src="../../../static/images/my/right.png" style="width: 12rpx;height: 25rpx;"></image>
					</view>
				</view>
			</view>
			<view class="usermain-item item-padding " @click="openPickerlocation" style="border-bottom:none;">
				<view>{{$t('pal.szd')}}</view>
				<view>
					<view class="cu-form-group">
						<u--input :placeholder="$t('pal.plaszd')" border="none" v-model="location"
							disabledColor="#FFFFFF" :disabled="true" inputAlign="right"></u--input>
						<image src="../../../static/images/my/right.png" style="width: 12rpx;height: 25rpx;"></image>
					</view>
				</view>
			</view>

		</view>

		<view class="usermain">
			<view class="usermain-item item-padding " @click="incomeshow = true">
				<view>{{$t('pal.ysr')}}</view>
				<view>
					<view class="cu-form-group">
						<u--input :placeholder="$t('pal.playsr')+ '('+$t('jy.xt')+')'" border="none"
							v-model="formData.monthlyIncome" disabledColor="#FFFFFF" :disabled="true"
							inputAlign="right"></u--input>
						<image src="../../../static/images/my/right.png" style="width: 12rpx;height: 25rpx;"></image>
					</view>
				</view>
			</view>
			<view class="usermain-item item-padding ">
				<view class="itename" style="width: 100rpx;">{{$t('pal.hk')}}</view>
					<view class="cu-form-group">
						<u-radio-group v-model="formData.maritalStatus" placement="row">
							<u-radio shape="circle" :label="$t('pal.wh')" active-color="#FE6D70" :name="1"></u-radio>
							<u-radio shape="circle" :label="$t('pal.ly')" active-color="#FE6D70" :name="2"
								:customStyle="{marginLeft: '10rpx'}"></u-radio>
							<u-radio shape="circle" :label="$t('pal.yh')" active-color="#FE6D70" :name="3"
								:customStyle="{marginLeft: '10rpx'}"></u-radio>
							<u-radio shape="circle" :label="$t('pal.so')" active-color="#FE6D70" :name="4"
								:customStyle="{marginLeft: '10rpx'}"></u-radio>
						</u-radio-group>
					</view>
			</view>
			<view class="usermain-item item-padding ">
				<view class="itename">{{$t('pal.ywfc')}}</view>
				<view class="cu-form-group">
					<u-radio-group v-model="formData.isHouse">
						<u-radio shape="circle" :label="$t('pal.you')" active-color="#FE6D70" :name="1"></u-radio>
						<u-radio shape="circle" :label="$t('pal.wu')" active-color="#FE6D70" :name="0"
							:customStyle="{marginLeft: '30rpx'}"></u-radio>
					</u-radio-group>
				</view>
			</view>
			<view class="usermain-item item-padding ">
				<view class="itename">{{$t('pal.ywgc')}}</view>
				<view class="cu-form-group">
					<u-radio-group v-model="formData.isCar">
						<u-radio shape="circle" :label="$t('pal.you')" active-color="#FE6D70" :name="1"></u-radio>
						<u-radio shape="circle" :label="$t('pal.wu')" active-color="#FE6D70" :name="0"
							:customStyle="{marginLeft: '30rpx'}"></u-radio>
					</u-radio-group>
				</view>
			</view>
			<view class="usermain-item item-padding ">
				<view class="itename">{{$t('pal.yylt')}}</view>
				<view class="cu-form-group">
					<u-radio-group v-model="formData.isVoiceChat">
						<u-radio shape="circle" :label="$t('pal.shi')" active-color="#FE6D70" :name="1"></u-radio>
						<u-radio shape="circle" :label="$t('pal.fou')" active-color="#FE6D70" :name="0"
							:customStyle="{marginLeft: '30rpx'}"></u-radio>
					</u-radio-group>
				</view>
			</view>
			<view class="usermain-item item-padding " v-if="formData.isVoiceChat==1">
				<view class="itename">{{$t('pal.yypay')}}({{$t('purse.bi')}})</view>
				<view>
					<view class="cu-form-group">
						<u--input :placeholder="$t('pal.palyypay')" border="none" v-model="formData.voiceChatPrice"
							inputAlign="right"></u--input>
						<image src="../../../static/images/my/right.png" style="width: 12rpx;height: 25rpx;"></image>
					</view>
				</view>
			</view>
			<view class="usermain-item item-padding " :style="formData.isVideoChat!=1?'border-bottom:none;':''">
				<view class="itename">{{$t('pal.splt')}}</view>
				<view class="cu-form-group">
					<u-radio-group v-model="formData.isVideoChat">
						<u-radio shape="circle" :label="$t('pal.shi')" active-color="#FE6D70" :name="1"></u-radio>
						<u-radio shape="circle" :label="$t('pal.fou')" active-color="#FE6D70" :name="0"
							:customStyle="{marginLeft: '30rpx'}"></u-radio>
					</u-radio-group>
				</view>
			</view>
			<view class="usermain-item item-padding " v-if="formData.isVideoChat==1" style="border-bottom:none;">
				<view class="itename">{{$t('pal.sppay')}}({{$t('purse.bi')}})</view>
				<view>
					<view class="cu-form-group">
						<u--input :placeholder="$t('pal.plasppay')" border="none" v-model="formData.videoChatPrice"
							inputAlign="right"></u--input>
						<image src="../../../static/images/my/right.png" style="width: 12rpx;height: 25rpx;"></image>
					</view>
				</view>
			</view>
		</view>

		<view class="usermain">
			<view class="padding-lr padding-top  title">{{$t('pal.xqah')}}</view>
			<view class="padding-lr-xs padding-bottom-xs">

				<view class="padding" v-if="formData.status==1">{{formData.hobbiesInterests}}</view>
				<u--textarea autoHeight v-model="formData.hobbiesInterests" border="none" v-else
					:placeholder="$t('pal.plaxqah')"></u--textarea>
			</view>
		</view>
		<view class="usermain">
			<view class="padding-lr padding-top  title">{{$t('pal.about')}}</view>
			<view class="padding-lr-xs padding-bottom-xs">
				<view class="padding" v-if="formData.status==1">{{formData.introduceYourself}}</view>
				<u--textarea autoHeight v-model="formData.introduceYourself" border="none" v-else
					:placeholder="$t('pal.plaabout')"></u--textarea>
			</view>
		</view>


		<view class="footer-btn" v-if="formData.status!=1">
			<view class="usermain-btn" @click="messagebtn()">{{$t('user.save')}}</view>
		</view>

		<!-- 选择生日 -->
		<u-datetime-picker ref="datetimePicker" :show="birthdayShow" v-model="value1" mode="date"
			@confirm="confirmbirth" @cancel="birthdayShow = false" :minDate="minDate" :cancelText="$t('index.qx')"
			:confirmText="$t('index.sure')"></u-datetime-picker>
		<!-- 学历 -->
		<u-picker :show="xlshow" :columns="xllist" @confirm="confirmxl" @cancel="xlshow = false"
			:cancelText="$t('index.qx')" :confirmText="$t('index.sure')"></u-picker>

		<!-- 月收入 -->
		<u-picker :show="incomeshow" :columns="incomelist" @confirm="confirmincome" @cancel="incomeshow = false"
			:cancelText="$t('index.qx')" :confirmText="$t('index.sure')"></u-picker>

	</view>
</template>

<script>
	import configdata from '@/common/config.js';
	import {
		showLoading
	} from '@/common/queue.js';
	export default {
		data() {
			return {
				checked: true, //是否对外显示

				phone: '',
				formData: {
					status: null,
					userIssueId: '',
					userImages: [], //个人形象照
					userName: '', //昵称
					age: '', //年龄
					sex: 1, //性别
					birthday: '', //生日
					height: '', //身高
					weight: '', //体重
					qualification: '', //学历
					monthlyIncome: '', //月收入
					maritalStatus: 1, //婚姻状况
					isHouse: 1, //有无房产
					isCar: 1, //购车情况
					occupation: '', //职业
					corporation: '', //公司名称
					homeTownProvince: '', //家乡省
					homeTownCity: '', //家乡市
					homeTownDistricts: '', //家乡区
					addressProvince: '', //所在地省
					addressCity: '', //所在地市
					addressDistricts: '', //所在地区
					hobbiesInterests: '', //兴趣爱好
					introduceYourself: '', //关于我

					isVoiceChat: 1, //是否开启语音聊天 1是
					voiceChatPrice: '', //语音聊天收费
					isVideoChat: 1, //是否开启视频聊天 1是
					videoChatPrice: '', //视频聊天收费


					wxNumber: '', //微信号
				},
				userImglist: [], //个人形象照

				birthdayShow: false,
				value1: Number(new Date()),

				home: '', //家乡
				location: '', //所在地
				count: 1,
				xlshow: false,
				xllist: [],
				showhome: false,
				showlocation: false,

				incomelist: [],
				incomeshow: false,


				disabled: false,
				disableds: false,
				minDate: new Date(1924, 0, 1).getTime(),



				minVoiceChatPrice: 0,
				maxVoiceChatPrice: 0,
				minVideoChatPrice: 0,
				maxVideoChatPrice: 0,
				addType: -1 ,//1  家乡  2 所在地

			};
		},
		onLoad(e) {
			uni.setNavigationBarTitle({
				title: this.$t('jy.title')
			})
			uni.showLoading({
				title: this.$t('loadingText.jzz') + '...' //'加载中...'
			})

			this.minVoiceChatPrice = uni.getStorageSync('minVoiceChatPrice')
			this.maxVoiceChatPrice = uni.getStorageSync('maxVoiceChatPrice')
			this.minVideoChatPrice = uni.getStorageSync('minVideoChatPrice')
			this.maxVideoChatPrice = uni.getStorageSync('maxVideoChatPrice')

			this.getUserInfo()
			this.getxllist()
			this.getincomelist()

		},
		onShow() {
			let that = this
			uni.$once('Appaddress', function(data) {
				console.log('监听到事件来自 Appaddress ，携带参数 msg 为：' + data);
				let add = JSON.parse(data.content)
				if(that.addType==1){
					that.formData.homeTownProvince =add.province
					that.formData.homeTownCity = add.city
					that.formData.homeTownDistricts = add.county
					if (add.province == add.city) {
						that.home = that.formData.homeTownCity + ' ' + that.formData
							.homeTownDistricts
					} else {
						that.home = that.formData.homeTownProvince + ' ' + that.formData
							.homeTownCity + ' ' + that.formData.homeTownDistricts
					}
				}else{
					that.formData.addressProvince = add.province
					that.formData.addressCity = add.city
					that.formData.addressDistricts = add.county
					
					if (add.province == add.city) {
						that.location = that.formData.addressCity + ' ' + that.formData
							.addressDistricts
					} else {
						that.location = that.formData.addressProvince + ' ' + that.formData
							.addressCity + ' ' + that.formData
							.addressDistricts
					}
				}
				console.log('结束复制', add)
			})
		},
		methods: {
			goUserinfo() {
				uni.navigateTo({
					url: '/pages/my/userInfo'
				})
			},

			//选择月收入
			confirmincome(e) {
				console.log(e)
				this.formData.monthlyIncome = e.value[0]
				this.incomeshow = false
			},
			getincomelist() { //月收入
				this.$Request.getT('/app/common/type/1050').then(res => { //月入配置	1050
					if (res.code == 0) {
						if (res.data && res.data.value) {
							let xldata = res.data.value.split(',')
							this.incomelist = [xldata]
						}
					}
				});
			},
			// 选择所在地
			openPickerlocation() {
				let that = this
				that.addType = 2
				
				// #ifdef APP
				uni.navigateTo({
					url: '/pages/index/webView?url=http://192.168.0.134:8080/my/address/addy'
				});
				// #endif
				
				// #ifdef H5
				uni.chooseLocation({
					success: function(res) {
						console.log('位置名称：' + res.name);
						console.log('详细地址：' + res.address);
						console.log('纬度：' + res.latitude);
						console.log('经度：' + res.longitude);
						let data = {
							lat: res.latitude,
							lng: res.longitude
						}
						that.$Request.get("/app/Login/selectCity", data).then(ret => {
							if (ret.code == 0) {
								console.log('获取省市区：', ret.data);
								that.formData.addressProvince = ret.data.province
								that.formData.addressCity = ret.data.city
								that.formData.addressDistricts = ret.data.district
				
								if (ret.data.province == ret.data.city) {
									that.location = that.formData.addressCity + ' ' + that.formData
										.addressDistricts
								} else {
									that.location = that.formData.addressProvince + ' ' + that.formData
										.addressCity + ' ' + that.formData
										.addressDistricts
								}
				
							}
						});
				
					}
				});
				// #endif
			
			},
			//选择家乡
			openPickerHome() {
				let that = this
				that.addType = 1
				// #ifdef APP
				uni.navigateTo({
					url: '/pages/index/webView?url=http://192.168.0.134:8080/my/address/addy'
				});
				// #endif

				// #ifdef H5
				uni.chooseLocation({
					success: function(res) {
						console.log('位置名称：' + res.name);
						console.log('详细地址：' + res.address);
						console.log('纬度：' + res.latitude);
						console.log('经度：' + res.longitude);
						let data = {
							lat: res.latitude,
							lng: res.longitude
						}
						that.$Request.get("/app/Login/selectCity", data).then(ret => {
							if (ret.code == 0) {
								console.log('获取省市区：', ret.data);
								that.formData.homeTownProvince = ret.data.province
								that.formData.homeTownCity = ret.data.city
								that.formData.homeTownDistricts = ret.data.district
								if (ret.data.province == ret.data.city) {
									that.home = that.formData.homeTownCity + ' ' + that.formData
										.homeTownDistricts
								} else {
									that.home = that.formData.homeTownProvince + ' ' + that.formData
										.homeTownCity + ' ' + that.formData.homeTownDistricts
								}

							}
						});

					}
				});
				// #endif



			},

			//选择学历
			confirmxl(e) {
				// console.log(e)
				this.formData.qualification = e.value[0]
				this.xlshow = false
			},
			getxllist() { //学历
				this.$Request.getT('/app/common/type/1049').then(res => { //学历配置	1049
					if (res.code == 0) {
						if (res.data && res.data.value) {
							let xldata = res.data.value.split(',')
							this.xllist = [xldata]
						}
					}
				});
			},
			confirmbirth(e) {
				// console.log(e)
				this.formData.birthday = uni.$u.timeFormat(e.value, 'yyyy-mm-dd')
				this.birthdayShow = false
			},
			uploadImg() {
				let that = this;
				that.count = 9 - that.userImglist.length

				uni.chooseImage({
					count: that.count,
					sourceType: ['album', 'camera'],
					success: res => {
						for (let i = 0; i < res.tempFilePaths.length; i++) {
							// that.$queue.showLoading("上传中...");
							uni.showLoading({
								title: that.$t('loadingText.scz')
							})
							uni.uploadFile({ // 上传接口
								// url: this.config("APIHOST1") + '/alioss/upload', //真实的接口地址
								url: 'https://xiangqinv2.xianmaxiong.com/sqx_fast/alioss/upload', //真实的接口地址
								filePath: res.tempFilePaths[i],
								name: 'file',
								success: (uploadFileRes) => {
									that.userImglist.push(JSON.parse(uploadFileRes.data).data)
									uni.hideLoading();
								}
							});
						}
					}
				})
			},
			config: function(name) {
				var info = null;
				if (name) {
					var name2 = name.split("."); //字符分割
					if (name2.length > 1) {
						info = configdata[name2[0]][name2[1]] || null;
					} else {
						info = configdata[name] || null;
					}
					if (info == null) {
						let web_config = cache.get("web_config");
						if (web_config) {
							if (name2.length > 1) {
								info = web_config[name2[0]][name2[1]] || null;
							} else {
								info = web_config[name] || null;
							}
						}
					}
				}
				return info;
			},
			//获取征友信息

			getUserInfo() {
				let userId = uni.getStorageSync('userId')
				this.$Request.get("/app/userIssue/selectUserIssueDetailsByUserId").then(res => {
					if (res.code == 0 && res.data) {
						uni.hideLoading();
						this.location = res.data.addressProvince + ' ' + res.data.addressCity + ' ' + res.data
							.addressDistricts
						this.home = res.data.homeTownProvince + ' ' + res.data.homeTownCity + ' ' + res.data
							.homeTownDistricts
						this.formData = res.data
						if (res.data.maritalStatus) {
							this.formData.maritalStatus = Number(res.data.maritalStatus)
						}
						if (res.data.isHouse) {
							this.formData.isHouse = Number(res.data.isHouse)
						}
						if (res.data.isCar) {
							this.formData.isCar = Number(res.data.isCar)
						}

						if (res.data.hobbiesInterests) {
							this.formData.hobbiesInterests = res.data.hobbiesInterests
						}
						if (res.data.introduceYourself) {
							this.formData.introduceYourself = res.data.introduceYourself
						}


						if (this.formData.userImages) {
							this.userImglist = this.formData.userImages.split(',')
						}

					} else {
						this.getUserInfos()
					}

				});
			},
			//获取用户信息
			getUserInfos() {
				let userId = uni.getStorageSync('userId')
				this.$Request.get("/app/user/selectUserById").then(res => {
					if (res.code == 0) {
						this.formData.userName = res.data.userName
						this.formData.age = res.data.age
						this.formData.sex = res.data.sex
						this.formData.birthday = res.data.birthday
						this.formData.height = res.data.height
						this.formData.weight = res.data.weight

					}
					uni.hideLoading();
				});


			},
			// 保存
			messagebtn() {
				this.formData.userImages = this.userImglist
				this.formData.userImages = this.formData.userImages.toString()
				if (!this.formData.userImages) {
					uni.showToast({
						title: this.$t('jy.plaxxzp'), //请上传个人形象展示图
						icon: "none"
					})
					return
				}

				if (!this.formData.height) {
					uni.showToast({
						title: this.$t('user.plaheight'), //请输入身高
						icon: "none"
					})
					return
				}
				if (!this.formData.weight) {
					uni.showToast({
						title: this.$t('user.plaweight'), //请输入体重
						icon: "none"
					})
					return
				}

				if (!this.formData.qualification) {
					uni.showToast({
						title: this.$t('jy.plaxl'), //请选择学历
						icon: "none"
					})
					return
				}

				if (!this.home) {
					uni.showToast({
						title: this.$t('pal.plajx'), //请选择家乡地址
						icon: "none"
					})
					return
				}
				if (!this.location) {
					uni.showToast({
						title: this.$t('pal.plaszd'), //请选择所在地
						icon: "none"
					})
					return
				}

				if (this.formData.isVoiceChat != 1 || this.formData.isVoiceChat != 1) {
					uni.showToast({
						title: this.$t('pal.yysp'), //语音聊天和视频聊天最少开启一个
						icon: "none"
					})
					return
				}


				if (this.formData.isVoiceChat == 1) {
					console.log(this.formData.voiceChatPrice)
					if (!this.formData.voiceChatPrice) {
						uni.showToast({
							title: this.$t('pal.palyypay'), //请填语音聊天收费价格
							icon: "none"
						})
						return
					}
					if (Number(this.minVideoChatPrice) > Number(this.formData.voiceChatPrice)) {
						uni.showToast({
							title: this.$t('pal.palyypaymin') + this.minVideoChatPrice + this.$t(
								'purse.bi'), //请填语音聊天价格不能低于
							icon: "none"
						})
						return
					}
					if (Number(this.maxVideoChatPrice) < Number(this.formData.voiceChatPrice)) {
						uni.showToast({
							title: this.$t('pal.palyypaymax') + this.maxVideoChatPrice + this.$t(
								'purse.bi'), //请填语音聊天价格不能大于
							icon: "none"
						})
						return
					}

				}

				if (this.formData.isVideoChat == 1) {
					console.log(this.formData.videoChatPrice)
					if (!this.formData.videoChatPrice) {
						uni.showToast({
							title: this.$t('pal.plasppay'), //请填视频聊天收费价格
							icon: "none"
						})
						return
					}
					if (Number(this.minVideoChatPrice) > Number(this.formData.videoChatPrice)) {
						uni.showToast({
							title: this.$t('pal.plasppaymin') + this.minVideoChatPrice + this.$t(
								'purse.bi'), //请填视频聊天价格不能低于
							icon: "none"
						})
						return
					}
					console.log(this.formData.videoChatPrice > this.maxVideoChatPrice)
					if (Number(this.formData.videoChatPrice) > Number(this.maxVideoChatPrice)) {
						uni.showToast({
							title: this.$t('pal.plasppaymax') + this.maxVideoChatPrice + this.$t(
								'purse.bi'), //请填视频聊天价格不能大于
							icon: "none"
						})
						return
					}
				}
				if (!this.formData.hobbiesInterests) {
					uni.showToast({
						title: this.$t('pal.plaxqah'), //请填写兴趣爱好
						icon: "none"
					})
					return
				}
				if (!this.formData.introduceYourself) {
					uni.showToast({
						title: this.$t('pal.plaabout'), //请填写关于我
						icon: "none"
					})
					return
				}

				let that = this

				uni.showLoading({
					title: that.$t('loadingText.tjz') + '...', //提交中
				})
				that.formData.userId = uni.getStorageSync('userId')
				that.$Request.postJson("/app/userIssue/insertUserIssue", that.formData).then(res => {
					if (res.code === 0) {
						uni.showToast({
							title: that.$t('pal.thok'), //提交成功
							icon: "none"
						})
						that.getUserInfo()
					} else {
						uni.showToast({
							title: res.msg,
							icon: "none"
						})
					}
					uni.hideLoading()
				})
				// }
			},
			// 上传主页图删除
			removeImg(index, ind) {
				this.userImglist.splice(index, 1)
			},
		}

	};
</script>

<style>
	page {
		background: #F2F2F7;
	}

	button {
		padding: 0;
		margin: 0
	}

	button::after {
		border: none;
		padding: 0 !important;
	}

	.title {
		font-size: 32rpx;
		font-family: PingFang SC;
		font-weight: bold;
		color: #000000;
	}

	.usermain {
		background: #FFFFFF;
		/* color: #333333; */
		border-radius: 24rpx;
		margin: 30rpx;
	}

	.usermain-item {
		display: flex;
		align-items: center;
		margin: 0 40rpx;
		padding: 10rpx 0;
		justify-content: space-between;
		border-bottom: 1rpx solid #e8e8e8;
		/* border-bottom: 2rpx solid #f2f2f2; */
	}

	.huibox {
		width: 202rpx;
		height: 202rpx;
		background: #F0F1F5;
		border-radius: 16rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		position: relative;
		z-index: 99;
	}


	.itename {
		width: 240rpx;
	}

	.cu-form-group {
		padding: 0;
		background: #FFFFFF;
		text-align: right;
	}

	.cu-form-group input {
		background: #FFFFFF;
		font-size: 28rpx;
		color: #000000;

	}

	.footer-btn {
		padding: 30rpx;
	}

	.footer-btn .usermain-btn {
		width: 100%;
		height: 100rpx;
		background: linear-gradient(111deg, #FE6D70 0%, #FC8C80 100%);
		border-radius: 24rpx;
		font-size: 32rpx;
		font-family: PingFang SC;
		font-weight: bold;
		color: #FFFFFF;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	::v-deep .u-radio-group--row {
		flex-wrap: wrap;
		justify-content: end;
	}
</style>