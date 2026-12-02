<template>
	<view v-if="shangxianSelect != '否'" style="padding-bottom: 50rpx;">
		<view class="text-red bg-white padding margin" style="margin-bottom: -32upx;">   按照相关规定！活动组织者需要进行实名认证后才可发布！我们会对您的信息保密，请填写本人真实信息</view>

		<view class="text-center text-red bg-white " v-if="status===2">{{form.remek}}</view>

		<view class="text-center bg-white padding-tb-sm" style="color: green;" v-if="status===0">
			审核中
		</view>
		<view class="padding">
			<view class="padding bg radius">
				<u-form labelWidth="200rpx" :model="form" ref="uForm" label-position="top" :label-style='lableStyle'>
					<u-form-item label="真实姓名" :border-bottom='false'>
						<u-input :disabled="disabled" placeholder="请输入真实姓名" v-model="form.name" />
					</u-form-item>
					<u-form-item label="证件号码" :border-bottom='false'>
						<u-input :disabled="disabled" placeholder="请输入身份证号码" v-model="form.idNumber" />
					</u-form-item>
					<!-- <u-form-item label="省市区" :border-bottom='false'  @click="open()">
						<u-input placeholder="请选择省市区" v-model="shiqu" :readonly="true" disabledColor="#FFFFFF"/>
					</u-form-item> -->
				</u-form>
			</view>
			<!-- <view class="padding bg radius margin-top" v-if="cashType==0">
				<view class="text-lg">上传身份证正面</view>
				<view class="margin-top"
					style="border: 2rpx dashed #484B74; width: 100%;height: 320rpx;position: relative;">
					<view style="text-align: center;margin: 80rpx auto 0;" @click="addImages(1)" v-if="!form.front">
						<image src="../static/photo.png" mode="widthFix" style="width: 73rpx;"></image>
						<view class="text-sm text-gray margin-top-sm">添加身份证正面</view>
					</view>
					<image @click="disabled? '':addImages(1)" v-else :src="form.front"
						style="width: 100%;height: 320rpx;"></image>
				</view>
			</view> -->
			<!-- <view class="padding bg radius margin-top"  v-if="cashType==0">
				<view class="text-lg">上传身份证反面</view>
				<view class="margin-top"
					style="border: 2rpx dashed #484B74; width: 100%;height: 320rpx;position: relative;">
					<view style="text-align: center;margin: 80rpx auto 0;" @click="addImages(2)" v-if="!form.back">
						<image src="../static/photo.png" mode="widthFix" style="width: 73rpx;"></image>
						<view class="text-sm text-gray margin-top-sm">添加身份证反面</view>
					</view>
					<image @click="disabled? '':addImages(2)" v-else :src="form.back"
						style="width: 100%;height: 320rpx;"></image>
				</view>
			</view> -->
		</view>
		<view class="margin-lr">
			<view v-if="!disabled" @click="submit" class="flex align-center justify-center"
				style="width: 100%;height: 80rpx;border-radius: 40rpx;background: #000000;color: #1EB05F;">
				提交认证
			</view>
		</view>

		<uv-picker ref="picker" :columns="addressList" :loading="loading" keyName="name" @change="change"
			@confirm="confirm">
		</uv-picker>
	</view>

</template>

<script>
	import configdata from '../../common/config.js';
	export default {
		data() {
			return {
				shangxianSelect: '否',
				form: {
					name: '',
					idNumber: '',
					front: '',
					back: '',
					remek: '',
					province:'',// 省
					city:'',// 市
					district:'',// 区
				},
				shiqu: '',
				skillImg: [],
				lifeImg: [],
				disabled: false,
				lableStyle: {
					fontSize: '32upx'
				},
				// customStyle: {
				// 	backgroundColor: '#1EB05F',
				// 	border: 0
				// },
				// customStyle1: {
				// 	backgroundColor: '#ccc',
				// 	border: 0
				// },
				count: '',
				status: '',
				loading: true,
				provinces: [], //省
				citys: [], //市
				areas: [], //区
				pickerValue: [0, 0, 0],
				defaultValue: [3442, 1, 2],
				prevIndex: 0,
				cashType:0
			}
		},
		onLoad(option) {
			console.log(this.shangxianSelect)
			if(option.cashType){
				this.cashType = option.cashType
			}else{
				this.cashType = 0
			}
			// #ifdef MP-WEIXIN
			this.shangxianSelect = this.$queue.getData('shangxianSelect');
			// #endif
			// #ifndef MP-WEIXIN
			this.shangxianSelect = '是';
			// #endif
			this.getUserInfo()
			this.getData();
		},
		computed: {
			addressList() {
				return [this.provinces, this.citys, this.areas];
			}
		},
		methods: {
			getData() {
				uni.request({
					method: 'GET',
					url: '../static/example/regions.json',
					success: res => {
						const {
							statusCode,
							data
						} = res
						if (statusCode === 200) {
							// console.log('获取的数据：', res);
							this.provinces = data.sort((left, right) => (Number(left.code) > Number(right
								.code) ? 1 : -1));
							console.log(this.provinces)
							this.handlePickValueDefault()
							setTimeout(() => {
								this.loading = false
							}, 200)
						}
					}
				})
			},
			handlePickValueDefault() {
				// 设置省
				this.pickerValue[0] = this.provinces.findIndex(item => Number(item.id) === this.defaultValue[0]);
				// 设置市
				this.citys = this.provinces[this.pickerValue[0]]?.children || [];
				this.pickerValue[1] = this.citys.findIndex(item => Number(item.id) === this.defaultValue[1]);
				// 设置区
				this.areas = this.citys[this.pickerValue[1]]?.children || [];
				this.pickerValue[2] = this.areas.findIndex(item => Number(item.id) === this.defaultValue[2]);
				// 重置下位置
				this.$refs.picker.setIndexs([this.pickerValue[0], this.pickerValue[1], this.pickerValue[2]]);
			},
			change(e) {
				if (this.loading) return;
				const {
					columnIndex,
					index
				} = e
				// 改变了省
				if (columnIndex === 0) {
					this.prevIndex = index;
					this.citys = this.provinces[index]?.children || []
					this.areas = this.citys[0]?.children || []
					this.$refs.picker.setIndexs([index, 0, 0])
				} else if (columnIndex === 1) {
					this.areas = this.citys[index]?.children || []
					this.$refs.picker.setIndexs([this.prevIndex, index, 0])
				}
			},
			open() {
				console.log('选择城市')
				this.$refs.picker.open();
				this.handlePickValueDefault()
			},
			confirm(e) {
				console.log('确认选择的地区：', e);
				this.province = 
				this.city = 
				this.district = 
				
				uni.showToast({
					icon: 'none',
					title: `${e.value[0].name}/${e.value[1].name}/${e.value[2].name}`
				})
			},
			// 上传主页图删除
			removeImg(index, ind) {
				if (ind == 1) {
					this.skillImg.splice(index, 1)
				} else if (ind == 2) {
					this.lifeImg.splice(index, 1)
				}
			},
			submit() {
				if (!this.form.name) {
					uni.showToast({
						title: '请输入真实姓名',
						icon: 'none',
						duration: 1000
					})
					return;
				}
				if (!this.form.idNumber) {
					uni.showToast({
						title: '请输入身份证号',
						icon: 'none',
						duration: 1000
					})
					return;
				}
				let regX = /^[1-9]\d{5}(18|19|([23]\d))\d{2}((0[1-9])|(10|11|12))(([0-2][1-9])|10|20|30|31)\d{3}[0-9Xx]$/;
				if (!regX.test(this.form.idNumber)) {
					uni.showToast({
						title: '请输入正确的身份证号',
						icon: 'none',
						duration: 1000
					})
					return;
				}
				// if(this.cashType==0){
				// 	if (!this.form.front) {
				// 		uni.showToast({
				// 			title: '请上传身份证正面',
				// 			icon: 'none',
				// 			duration: 1000
				// 		})
				// 		return;
				// 	}
				// 	if (!this.form.back) {
				// 		uni.showToast({
				// 			title: '请上传身份证反面',
				// 			icon: 'none',
				// 			duration: 1000
				// 		})
				// 		return;
				// 	}
				// }
				
				this.$Request.post("/app/userCertification/insert", this.form).then(res => {
					if (res.code == 0) {
						uni.showToast({
							title: '认证提交成功！',
							icon: 'none'
						})
						setTimeout(function() {
							uni.navigateBack()
						}, 1000)
					} else {
						uni.showToast({
							title: res.msg,
							icon: 'none'
						})
					}
				});
			},
			getUserInfo() {
				this.$Request.get("/app/userCertification/queryInsert").then(res => {
					if (res.code == 0) {
						if (res.data) {
							this.form.name = res.data.name ? res.data.name : ''
							this.form.idNumber = res.data.idNumber ? res.data.idNumber : ''
							this.form.front = res.data.front ? res.data.front : ''
							this.form.back = res.data.back ? res.data.back : ''
							this.status = res.data.status
							if (res.data.status == 0 || res.data.status == 1) { //已通过
								this.disabled = true
							}
							if (res.data.status == 2) { //已拒绝
								this.form.remek = res.data.remek ? res.data.remek : ''
							}
						}
					}
				});
			},
			// 图片上传
			addImage(e) {
				if (e == 1) {
					var num = this.skillImg.length
					this.count = 9 - num
				} else if (e == 2) {
					var num = this.lifeImg.length
					this.count = 9 - num
				}
				let that = this
				uni.chooseImage({
					count: this.count,
					sourceType: ['album', 'camera'],
					success: res => {
						for (let i = 0; i < res.tempFilePaths.length; i++) {
							uni.showLoading({
								title: '上传中'
							});
							uni.uploadFile({ // 上传接口
								url: this.config("APIHOST1") + '/alioss/uploads', //真实的接口地址
								filePath: res.tempFilePaths[i],
								name: 'file',
								success: (uploadFileRes) => {
									uni.hideLoading();
									let url = JSON.parse(uploadFileRes.data)
									if (url.code == 0) {
										if (e == 1) {
											that.skillImg.push(url.data)
										} else if (e == 2) {
											that.lifeImg.push(url.data)
										}
									} else {
										uni.showToast({
											title: url.msg,
											icon: 'none'
										})
									}

								}
							});
						}
					}
				})
			},
			addImages(e) {
				uni.chooseImage({
					count: 1,
					sourceType: ['album', 'camera'],
					success: res => {
						for (let i = 0; i < 1; i++) {
							uni.showLoading({
								title: '上传中'
							});
							uni.uploadFile({ // 上传接口
								url: this.config("APIHOST1") + '/alioss/uploads', //真实的接口地址
								filePath: res.tempFilePaths[i],
								name: 'file',
								success: (uploadFileRes) => {
									uni.hideLoading();
									let url = JSON.parse(uploadFileRes.data)
									if (url.code == 0) {
										if (e == 1) {
											this.form.front = url.data
										} else {
											this.form.back = url.data
										}
									} else {
										uni.showToast({
											title: url.msg,
											icon: 'none'
										})
									}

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
		}
	}
</script>

<style>
	page {
		background: #F4F7FF;
	}

	.bg {
		background-color: #ffffff;
	}

	/* .u-input__textarea {
		color: #ffffff !important;
	} */
</style>