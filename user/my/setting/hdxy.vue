<template>
	<view style="font-size: 14px;line-height: 26px;padding: 32upx;" class="home1">
		<view style="font-size: 28upx;" v-html="content" ></view>
	</view>
</template>

<script>
	export default {
	    data() {
	        return {
				content:''
			}
	    },
		onLoad() {
			uni.setNavigationBarTitle({
				title:this.$t('set.fbxy')
			})
			this.getGuize();
		},
	    methods: {
			getGuize(){
				// 发布协议	833
				this.$Request.getT('/app/common/type/833').then(res => {
					if (res.code == 0) {
						if (res.data && res.data.value) {
							this.content = res.data.value
						}
					}
				});
			}
		}
	}
</script>

<style>
	page {
		background: #FFFFFF;
	}
</style>
