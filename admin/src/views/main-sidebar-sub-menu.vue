<template>
	<el-submenu v-if="menu.list && menu.list.length >= 1" :index="menu.menuId + ''"
		:popper-class="'site-sidebar--' + sidebarLayoutSkin + '-popper'">
		<template slot="title">
			<icon-svg :name="menu.icon || ''" class="site-sidebar__menu-icon"></icon-svg>
			<span>{{ menu.name }}</span>
		</template>
		<sub-menu v-for="item in menu.list" :key="item.menuId" :menu="item" :dynamicMenuRoutes="dynamicMenuRoutes">
		</sub-menu>
	</el-submenu>
	<el-menu-item v-else :index="menu.menuId + ''" @click="gotoRouteHandle(menu)">
		<el-badge class="item" v-if="menu.menuId==72&&chatNumDrz!=0" :value="chatNumDrz">
			<icon-svg :name="menu.icon || ''" class="site-sidebar__menu-icon"></icon-svg>
			<span>{{ menu.name }}</span>
		</el-badge>
		<el-badge class="item" v-else-if="menu.menuId==193&&chatNumDts!=0" :value="chatNumDts">
			<icon-svg :name="menu.icon || ''" class="site-sidebar__menu-icon"></icon-svg>
			<span>{{ menu.name }}</span>
		</el-badge>
    <el-badge class="item" v-else-if="menu.menuId==291&&numberDrrz!=0" :value="numberDrrz">
    	<icon-svg :name="menu.icon || ''" class="site-sidebar__menu-icon"></icon-svg>
    	<span>{{ menu.name }}</span>
    </el-badge>
    <el-badge class="item" v-else-if="menu.menuId==307&&numberQsh!=0" :value="numberQsh">
    	<icon-svg :name="menu.icon || ''" class="site-sidebar__menu-icon"></icon-svg>
    	<span>{{ menu.name }}</span>
    </el-badge>
    <el-badge class="item" v-else-if="menu.menuId==315&&numberTgsp!=0" :value="numberTgsp">
    	<icon-svg :name="menu.icon || ''" class="site-sidebar__menu-icon"></icon-svg>
    	<span>{{ menu.name }}</span>
    </el-badge>
    <el-badge class="item" v-else-if="menu.menuId==111&&numberDtgl!=0" :value="numberDtgl">
    	<icon-svg :name="menu.icon || ''" class="site-sidebar__menu-icon"></icon-svg>
    	<span>{{ menu.name }}</span>
    </el-badge>
    <el-badge class="item" v-else-if="menu.menuId==34&&numberTxdsh!=0" :value="numberTxdsh">
    	<icon-svg :name="menu.icon || ''" class="site-sidebar__menu-icon"></icon-svg>
    	<span>{{ menu.name }}</span>
    </el-badge>
    <el-badge class="item" v-else-if="menu.menuId==41&&numberTs!=0" :value="numberTs">
    	<icon-svg :name="menu.icon || ''" class="site-sidebar__menu-icon"></icon-svg>
    	<span>{{ menu.name }}</span>
    </el-badge>
    <el-badge class="item" v-else-if="menu.menuId==190&&numberZx!=0" :value="numberZx">
    	<icon-svg :name="menu.icon || ''" class="site-sidebar__menu-icon"></icon-svg>
    	<span>{{ menu.name }}</span>
    </el-badge>


		<div class="el-badge item" v-else>
			<icon-svg :name="menu.icon || ''" class="site-sidebar__menu-icon"></icon-svg>
			<span>{{ menu.name }}</span>
		</div>
	</el-menu-item>
</template>

<script>
	import SubMenu from './main-sidebar-sub-menu'
	export default {
		name: 'sub-menu',
		data() {
			return {
				chatNumDrz: 0, //实名认证
				chatNumDts: 0,
        numberDrrz:0,
        numberQsh:0,
        numberTgsp:0,
        numberDtgl:0,
        numberTxdsh:0,
        numberTs:0,
        numberZx:0,
			}
		},
		props: {
			menu: {
				type: Object,
				required: true,

			},
			dynamicMenuRoutes: {
				type: Array,
				required: true
			}
		},
		components: {
			SubMenu
		},
		computed: {
			sidebarLayoutSkin: {
				get() {
					return this.$store.state.common.sidebarLayoutSkin
				}
			}
		},
		methods: {
		// 通过menuId与动态(菜单)路由进行匹配跳转至指定路由
		gotoRouteHandle(menu) {
			// 点击即写入选中态，避免路由 meta 无 menuId 时 is-active 被清空
			this.$store.commit('common/updateMenuActiveName', menu.menuId + '')
			var route = this.dynamicMenuRoutes.filter(item => String(item.meta.menuId) === String(menu.menuId))
			if (route.length >= 1) {
				this.$router.push({
					name: route[0].name
				})
			} else if (menu.url) {
				// 兜底：动态路由未加载时，按菜单 url 推导路由名跳转（兼容静态路由）
				var name = menu.url.replace(/^\//, '').replace('/', '-')
				this.$router.push({
					name: name
				}).catch(() => {})
			}
		}
		},
		mounted() {
			setInterval(() => {
				if (this.$cookie.get('numberDrz')) {
					this.chatNumDrz = this.$cookie.get('numberDrz')
				}
				if (this.$cookie.get('numberDts')) {
					this.chatNumDts = this.$cookie.get('numberDts')
				}
        if (this.$cookie.get('numberDrrz')) {
        	this.numberDrrz = this.$cookie.get('numberDrrz')
        }
        if (this.$cookie.get('numberQsh')) {
        	this.numberQsh = this.$cookie.get('numberQsh')
        }
        if (this.$cookie.get('numberTgsp')) {
        	this.numberTgsp = this.$cookie.get('numberTgsp')
        }
        if (this.$cookie.get('numberDtgl')) {
        	this.numberDtgl = this.$cookie.get('numberDtgl')
        }
        if (this.$cookie.get('numberTxdsh')) {
        	this.numberTxdsh = this.$cookie.get('numberTxdsh')
        }
        if (this.$cookie.get('numberTs')) {
        	this.numberTs = this.$cookie.get('numberTs')
        }
        if (this.$cookie.get('numberZx')) {
        	this.numberZx = this.$cookie.get('numberZx')
        }


			}, 1000)
		},
	}
</script>
<style>
	.item {
		/* margin-top: 10px;
		margin-right: 40px; */

	}

	.el-badge__content.is-fixed.is-dot {
		right: -5px;
		top: 20px;
	}

	.el-badge__content.is-fixed {
		right: 0px;
		top: 20px;
	}
</style>
