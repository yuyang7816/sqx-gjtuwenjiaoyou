<template>
	<view>

	</view>
</template>

<script>
	export default {
		data() {
			return {
				province: '',
				city: '',
				county: '',
				cityaddress: '',
				detailaddress:'',
				latitude:'',
				longitude:'',
				userId:''
			}
		},
		onLoad(option) {
			console.log('---------')
			
			if(option.userId){
				console.log(option.userId)
				this.userId = option.userId
			}
			if(option.uuid){
				this.uuid = option.uuid
			}
			if(option.type){
				this.type = option.type
			}
			// this.getAdd()
			let that = this
			uni.chooseLocation({
				success: function(res) {
					console.log(res, '5555555555555'+this.userId)
					console.log('位置名称：' + res.name);
					console.log('详细地址：' + res.address);
					console.log('纬度：' + res.latitude);
					console.log('经度：' + res.longitude);
					that.detailaddress = res.name
					that.latitude = res.latitude
					that.longitude = res.longitude
					that.shengcheng(res.longitude, res.latitude)
				},
				fail: function(res) {
					console.log('地图加载失败')
					let data = {
						content:'',
						userId:that.userId,
						uuid:that.uuid,
						type:2
					}
					that.$Request.postJson('/app/message/saveMessageUser', data).then(red => {
						if (red.code == 0) {
							console.log('地址保存失败')
							uni.hideLoading()
							that.$queue.showToast(that.$t('user.baocun') + "!");
						
						} else {
							uni.hideLoading()
							that.$queue.showToast(red.msg);
						}
					});
				}
			});
		},
		onShow() {

		},
		methods: {
			
			shengcheng(longitude, latitude) {
				this.$Request.get('/app/Login/selectCity?lat=' + latitude + '&lng=' + longitude).then(res => {
					if (res.code === 0) {
						console.log(res.data,'获取长沙')
						if (res.data.city) {
							this.province = res.data.province
							this.city = res.data.city
							this.county = res.data.district
							this.cityaddress = res.data.province + res.data.city + res.data.district
						} else {
							this.city = res.data.address
							this.county = ''
							this.cityaddress = res.data.address
						}
						let add = {
							address: this.detailaddress,
							lat: this.latitude,
							lng: this.longitude,
							province: this.province,
							city: this.city,
							county: this.county,
							userId: this.userId,
							isDefault: '0',
						}
						let data = {
							content:add,
							userId:this.userId,
							uuid:this.uuid,
							type:this.type
						}
						console.log(data,'22222222',JSON.stringify(data))
						this.$Request.postJson('/app/message/saveMessageUser', data).then(red => {
							if (red.code == 0) {
								console.log('地址保存成功')
								uni.hideLoading()
								this.$queue.showToast(this.$t('user.baocun') + "!");
							
							} else {
								uni.hideLoading()
								this.$queue.showToast(red.msg);
							}
						});
					}
				});

			},
		}
	}
</script>

<style lang="less">

</style>