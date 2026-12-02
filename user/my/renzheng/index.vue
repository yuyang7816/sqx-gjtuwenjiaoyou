<template>
	<view style="padding-bottom: 50rpx;">
		<view class=" text-red bg-white padding-left padding-tb">{{$t('rz.tip')}}</view>

		<view class="text-center text-red bg-white " v-if="status===2">{{form.remek}}</view>

		<view class="text-center bg-white padding-tb-sm" style="color: green;" v-if="status===0">{{$t('rz.shz')}}</view>
		<view class="padding">
			<view class="padding bg radius">
				<u-form labelWidth="200rpx" :model="form" ref="uForm" label-position="top" :label-style='lableStyle'>
					<u-form-item :label="$t('rz.name')" :border-bottom='false'>
						<u-input :disabled="disabled" :placeholder="$t('rz.planame')" v-model="form.name" />
					</u-form-item>
					<u-form-item :label="$t('rz.numb')" :border-bottom='false'>
						<u-input :disabled="disabled" :placeholder="$t('rz.planumb')" v-model="form.idNumber" />
					</u-form-item>
				</u-form>
			</view>

		</view>
		<view class="margin-lr">
			<view v-if="!disabled" @click="submit" class="flex align-center justify-center"
				style="width: 100%;height: 80rpx;border-radius: 40rpx;background: linear-gradient(111deg, #FE6D70 0%, #FC8C80 100%);color: #FFFFFF;">
				{{$t('rz.tjrz')}}
			</view>
		</view>


	</view>

</template>

<script>
	import configdata from '@/common/config.js';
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
					province: '', // 省
					city: '', // 市
					district: '', // 区
				},
				shiqu: '',
				skillImg: [],
				lifeImg: [],
				disabled: false,
				lableStyle: {
					fontSize: '32upx'
				},
			
				count: '',
				status: '',
				loading: true,

				cashType: 0
			}
		},
		onLoad(option) {
			uni.setNavigationBarTitle({
				title: this.$t('rz.title')
			})
			if (option.cashType) {
				this.cashType = option.cashType
			} else {
				this.cashType = 0
			}
			// #ifdef MP-WEIXIN
			this.shangxianSelect = this.$queue.getData('shangxianSelect');
			// #endif
			// #ifndef MP-WEIXIN
			this.shangxianSelect = '是';
			// #endif
			this.getUserInfo()
		},

		methods: {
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
						title: this.$t('rz.planame'), //'请输入真实姓名',
						icon: 'none',
						duration: 1000
					})
					return;
				}
				if (!this.form.idNumber) {
					uni.showToast({
						title: this.$t('rz.planumb'), //'请输入身份证号',
						icon: 'none',
						duration: 1000
					})
					return;
				}
				// let regX = /^[1-9]\d{5}(18|19|([23]\d))\d{2}((0[1-9])|(10|11|12))(([0-2][1-9])|10|20|30|31)\d{3}[0-9Xx]$/;
				// if (!regX.test(this.form.idNumber)) {
				// 	uni.showToast({
				// 		title: this.$t('rz.planumbs'),//'请输入正确的身份证号',
				// 		icon: 'none',
				// 		duration: 1000
				// 	})
				// 	return;
				// }

				this.$Request.post("/app/userCertification/insert", this.form).then(res => {
					if (res.code == 0) {
						uni.showToast({
							title: this.$t('rz.tjok') + '！', //认证提交成功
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
					count: that.count,
					sourceType: ['album', 'camera'],
					success: res => {
						for (let i = 0; i < res.tempFilePaths.length; i++) {
							uni.showLoading({
								title: that.$t('loadingText.scz')//'上传中'
							});
							uni.uploadFile({ // 上传接口
								url: that.config("APIHOST1") + '/alioss/uploads', //真实的接口地址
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
								title: that.$t('loadingText.scz')//'上传中'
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