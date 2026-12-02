<template>
	<view>

		<view class="usermain">
			<view class="padding-lr padding-top  title">个人形象展示</view>
			<view class="flex flex-wrap padding-lr padding-tb-sm justify-between">
				<block v-if="userImglist.length>0">
					<view v-for="(item,index) in userImglist" :key="index"
						style="position: relative;margin-bottom: 10rpx;">
						<image :src="item?item:'../../static/logo.png'" class=""
							style="width: 202rpx;height:202rpx;border-radius: 16rpx;" mode="aspectFill"></image>
						<view style="z-index: 9;position: absolute;top: -15rpx;right: -15rpx;"
							@click="removeImg(index,1)">
							<u-icon name="close-circle-fill" color="#AC75FE" size="50rpx"></u-icon>
						</view>
					</view>
				</block>
				<view @click="uploadImg" v-if="userImglist.length<=8">
					<view class="huibox">
						<image src="../static/jiaoyou/add.png" style="width: 60rpx;height: 60rpx;"></image>
					</view>
				</view>
				<view class="huibox" style="height: 0;">

				</view>
			</view>

			<view class="padding-lr padding-top  title">基本信息</view>
			<view class="usermain-item item-padding ">
				<view>昵称</view>
				<view class="flex-sub"> 
					<view class="cu-form-group">
						<input type="nickname" v-model="formData.userName" placeholder="请填写昵称" />
					</view>
				</view>
			</view>

			<view class="usermain-item item-padding ">
				<view>性别</view>
				<view>
					<view class="cu-form-group">
						<u-radio-group v-model="formData.sex">
							<u-radio shape="circle" label="男" active-color="#AC75FE" :name="1"></u-radio>
							<u-radio shape="circle" label="女" active-color="#AC75FE" :name="2"
							 :customStyle="{marginLeft: '30rpx'}"></u-radio>
						</u-radio-group>
					</view>
				</view>
			</view>
			<view class="usermain-item item-padding ">
				<view>生日</view>
				<view class="flex-sub"> 
					<view class="cu-form-group" @click="birthdayShow = true">
						<u--input placeholder="请选择生日" v-model="formData.birthday" :disabled="true" inputAlign="right"
							disabledColor="#FFFFFF" border="none"></u--input>
						<image src="../../static/images/my/right.png" style="width: 12rpx;height: 25rpx;"></image>
					</view>

				</view>
			</view>
			<view class="usermain-item item-padding ">
				<view>身高(CM)</view>
				<view class="flex-sub"> 
					<view class="cu-form-group">
						<input type="number" v-model="formData.height" inputAlign="right" placeholder="请输入身高" />
					</view>
				</view>
			</view>
			<view class="usermain-item item-padding ">
				<view>体重(kg)</view>
				<view class="flex-sub"> 
					<view class="cu-form-group">
						<input type="number" v-model="formData.weight" inputAlign="right" placeholder="请输入体重" />
					</view>
				</view>
			</view>

			<view class="usermain-item item-padding ">
				<view>所在地</view>
				<view class="flex-sub"> 
					<view class="cu-form-group" @click="openMap()">
						<u--input placeholder="请选择所在地" v-model="formData.address" :disabled="true" inputAlign="right"
							disabledColor="#FFFFFF" border="none"></u--input>
						<image src="../../static/images/my/right.png" style="width: 12rpx;height: 25rpx;"></image>
					</view>
				</view>
			</view>

			<view class="usermain-item item-padding ">
				<view>申请人数</view>
				<view class="flex-sub"> 
					<view class="cu-form-group">
						<input type="number" v-model="formData.peopleNum" inputAlign="right" placeholder="请输入申请人数" />
					</view>
				</view>
			</view>
			<view class="usermain-item item-padding ">
				<view>曝光天数</view>
				<view class="flex-sub"> 
					<view class="cu-form-group">
						<input type="number" :disabled="isNewUser || formData.userIssueId?true:false" v-model="showDay"
							inputAlign="right" placeholder="请输入曝光天数" />
					</view>
				</view>
			</view>
		</view>


		<view class="usermain">
			<view class="padding-lr padding-top  title">我期望</view>
			<view class="padding-lr-xs padding-bottom-xs">
				<u--textarea autoHeight v-model="formData.expectation" border="none"
					placeholder="走心填写，邂逅更适合的ta"></u--textarea>
			</view>
		</view>
		<view class="usermain">
			<view class="padding-lr padding-top  title">我拒绝</view>
			<view class="padding-lr-xs padding-bottom-xs">

				<u--textarea autoHeight v-model="formData.refuse" border="none"
					placeholder="描绘出你心中理想的对象，说不定ta就在前方"></u--textarea>
			</view>
		</view>


		<view class="footer-btn">
			<view class="usermain-btn" @click="messagebtn()">
				<text v-if="!formData.userIssueId" style="margin-right: 10rpx;">
					{{getMoney}}金币
				</text>
				{{formData.userIssueId?'修改':'发布'}}

			</view>
		</view>

		<!-- 选择生日 -->
		<u-datetime-picker :show="birthdayShow" v-model="value1" mode="date" :minDate="50"
			@cancel="birthdayShow = false" @confirm="confirmbirth"></u-datetime-picker>




		<!-- 婚姻状况 -->
		<!-- <u-select v-model="marriageStatusshow" :list="marriageStatuslist" @confirm="confirmmarriageStatus"></u-select> -->




	</view>
</template>

<script>
	import configdata from '../../common/config.js';
	import {
		showLoading
	} from '../../common/queue.js';
	export default {
		data() {
			return {
				checked: true, //是否对外显示

				phone: '',
				formData: {
					userImages: '', //个人形象照
					userName: '', //昵称
					birthday: '', //生日
					sex: 1, //性别
					// age: '', //年龄
					height: '', //身高
					weight: '', //体重
					address: '', //所在地
					expectation: '', //我期望
					refuse: '', //我拒绝
					peopleNum: '', //申请人数
					userIssueId: '',
					latitude: '',
					longitude: ''
				},
				userImglist: [], //个人形象照
				// sex: 1,
				birthdayShow: false,
				home: '', //家乡
				location: '', //所在地
				count: 1,
				showlocation: false,
				value1: Number(new Date()),
				isNewUser: false, //是否是首次发布
				showDay: 1, //曝光天数
				money: 0, //发布费用(天)
			};
		},
		computed: {
			getMoney() {
				return (Number(this.money) * Number(this.showDay)).toFixed(2)
			},
		},
		onLoad(e) {
			// uni.showLoading({
			// 	title: '加载中...'
			// })
			// this.$Request.getT('/app/common/type/188').then(res => {
			// 	if (res.code == 0) {
			// 		if (res.data && res.data.value) {
			// 			if (res.data.value == '是') {
			// 				this.disableds = true
			// 			} else {
			// 				this.disableds = false
			// 			}
			// 		}
			// 	}
			// });
			this.getUserSendIsNew()
			if (e.userIssueId) {
				this.formData.userIssueId = e.userIssueId
				this.getUserInfo()
			} else {
				this.getUserInfos()
			}

		},
		methods: {
			//首次发布默认曝光天数
			getNewSendDay() {
				this.$Request.get('/app/common/type/1048').then(res => {
					if (res.code == 0) {
						this.showDay = res.data.value
					}
				})
			},
			//曝光收费（天）
			getShoDayMoney() {
				this.$Request.get('/app/common/type/1045').then(res => {
					if (res.code == 0) {
						this.money = res.data.value
					}
				})
			},
			//获取是否是首次发布
			getUserSendIsNew() {
				this.$Request.get("/app/user/selectUserById").then(res => {
					if (res.code == 0) {
						if (!res.data.isNewUser) {
							this.isNewUser = true
							this.getNewSendDay()
						} else {
							this.isNewUser = false
							this.getShoDayMoney()
						}
					}
				});
			},
			openMap() {
				let that = this
				uni.chooseLocation({
					success: function(res) {
						console.log('位置名称：' + res.name);
						console.log('详细地址：' + res.address);
						console.log('纬度：' + res.latitude);
						console.log('经度：' + res.longitude);
						that.formData.latitude = res.latitude
						that.formData.longitude = res.longitude

						that.selectCity(res.longitude, res.latitude);
					}
				});

			},
			//根据经纬度获取城市地址
			selectCity(longitude, latitude) {
				let that = this
				let data = {
					lat: latitude,
					lng: longitude
				}

				that.$Request.get("/app/Login/selectCity", data).then(res => {
					if (res.code == 0) {
						that.formData.address = res.data.city
					}
				});

			},
			//获取征友信息
			getUserInfo() {
				let userId = uni.getStorageSync('userId')
				this.$Request.getT("/app/userIssue/selectUserIssueDetails?userIssueId=" + this.formData.userIssueId).then(
					res => {
						if (res.code == 0) {
							this.formData = res.data
							if (res.data.userImages) {
								this.userImglist = res.data.userImages.split(',')
							}
						}
						uni.hideLoading();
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
			confirmbirth(e) {
				console.log(e)
				this.formData.birthday = uni.$u.timeFormat(e.value, 'yyyy-mm-dd');
				this.birthdayShow = false
			},
			uploadImg() {
				let that = this;
				that.count = 9 - that.userImglist.length
				console.log(that.count, '====')
				uni.chooseImage({
					count: that.count,
					sourceType: ['album', 'camera'],
					success: res => {
						for (let i = 0; i < res.tempFilePaths.length; i++) {
							that.$queue.showLoading("上传中...");
							uni.uploadFile({ // 上传接口
								// url: this.config("APIHOST1") + '/alioss/upload', //真实的接口地址
								url: 'https://spjygj.xianmxkj.com/sqx_fast/alioss/upload', //真实的接口地址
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
			// 保存
			messagebtn() {
				let userImages = this.userImglist
				this.formData.userImages = userImages.toString()
				if (!this.formData.userImages) {
					uni.showToast({
						title: "请上传个人形象展示图",
						icon: "none"
					})
					return
				}
				if (!this.formData.userName) {
					uni.showToast({
						title: "请填写昵称",
						icon: "none"
					})
					return
				}
				// if (!this.formData.age) {
				// 	uni.showToast({
				// 		title: "请填写年龄",
				// 		icon: "none"
				// 	})
				// 	return
				// }
				if (!this.formData.sex) {
					uni.showToast({
						title: "请选择性别",
						icon: "none"
					})
					return
				}
				if (!this.formData.birthday) {
					uni.showToast({
						title: "请选择生日",
						icon: "none"
					})
					return
				}
				if (!this.formData.height) {
					uni.showToast({
						title: "请输入身高",
						icon: "none"
					})
					return
				}
				if (!this.formData.weight) {
					uni.showToast({
						title: "请输入体重",
						icon: "none"
					})
					return
				}

				if (!this.formData.address) {
					uni.showToast({
						title: "请选择所在地",
						icon: "none"
					})
					return
				}

				if (!this.formData.peopleNum) {
					uni.showToast({
						title: "请输入申请人数",
						icon: "none"
					})
					return
				}
				if (this.formData.peopleNum <= 0) {
					uni.showToast({
						title: "申请人数必须大于1",
						icon: "none"
					})
					return
				}
				if (!this.showDay) {
					uni.showToast({
						title: "请输入曝光天数",
						icon: "none"
					})
					return
				}
				if (this.showDay < 1) {
					uni.showToast({
						title: "曝光天数最少为1天",
						icon: "none"
					})
					return
				}
				if (!this.formData.expectation) {
					uni.showToast({
						title: "请填写你的期望",
						icon: "none"
					})
					return
				}
				if (!this.formData.refuse) {
					uni.showToast({
						title: "请填写你的拒绝",
						icon: "none"
					})
					return
				}


				let that = this
				if (that.formData.userIssueId) {
					uni.showLoading({
						title: '修改中...',
					})
					that.formData.userId = uni.getStorageSync('userId')
					that.formData.day = this.showDay
					that.$Request.postJson("/app/userIssue/updateUserIssue", that.formData).then(res => {
						if (res.code === 0) {
							uni.showToast({
								title: '修改成功',
								icon: "none"
							})

							setTimeout(function() {
								uni.redirectTo({
									url: '/my/publish/list'
								})
							}, 1000)
						} else {
							uni.showToast({
								title: res.msg,
								icon: "none"
							})
						}
						uni.hideLoading()
					})
				} else {
					uni.showLoading({
						title: '提交中...',
					})
					that.formData.userId = uni.getStorageSync('userId')
					that.formData.day = this.showDay
					that.$Request.postJson("/app/userIssue/insertUserIssue", that.formData).then(res => {
						if (res.code === 0) {
							uni.showToast({
								title: '提交成功',
								icon: "none"
							})

							setTimeout(function() {
								uni.redirectTo({
									url: '/my/publish/list'
								})
							}, 1000)
						} else {
							uni.showToast({
								title: res.msg,
								icon: "none"
							})
						}
						uni.hideLoading()
					})
				}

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
		z-index: 9999;
		margin-bottom: 10rpx;
	}


	.usermain-item.item-padding {
		/* padding: 0; */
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
		box-shadow: 3rpx 6rpx 12rpx 0rpx #D3D4FF;
		border-radius: 24rpx;
		font-size: 32rpx;
		font-family: PingFang SC;
		font-weight: bold;
		color: #FFFFFF;
		display: flex;
		align-items: center;
		justify-content: center;
	}
</style>