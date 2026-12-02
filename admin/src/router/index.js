/**
 * 全站路由配置
 *
 * 建议:
 * 1. 代码中路由统一使用name属性跳转(不使用path属性)
 */
import Vue from 'vue'
import Router from 'vue-router'
import http from '@/utils/httpRequest'
import {isURL} from '@/utils/validate'
import {clearLoginInfo} from '@/utils'

Vue.use(Router)

// 开发环境不使用懒加载, 因为懒加载页面太多的话会造成webpack热更新太慢, 所以只有生产环境使用懒加载
const _import = require('./import-' + process.env.NODE_ENV)

// 全局路由(无需嵌套上左右整体布局)
const globalRoutes = [
	{path: '/404', component: _import('common/404'), name: '404', meta: {title: '404未找到'}},
	{path: '/login', component: _import('common/login'), name: 'login', meta: {title: '登录'}}
]

// 主入口路由(需嵌套上左右整体布局)
const mainRoutes = {
	path: '/',
	component: _import('main'),
	name: 'main',
	redirect: {name: 'home'},
	meta: {title: '主入口整体布局'},
	children: [
		// 通过meta对象设置路由展示方式
		// 1. isTab: 是否通过tab展示内容, true: 是, false: 否
		// 2. iframeUrl: 是否通过iframe嵌套展示内容, '以http[s]://开头': 是, '': 否
		// 提示: 如需要通过iframe嵌套展示内容, 但不通过tab打开, 请自行创建组件使用iframe处理!
		{path: '/home', component: _import('common/home'), name: 'home', meta: {title: '首页'}},
		{path: '/userList', component: _import('user/userList'), name: 'userList', meta: {title: '用户列表', isTab: true}},
		{path: '/allocationList',component: _import('allocation/allocationList'),name: 'allocationList',meta: {title: '配置列表', isTab: true}},
		{path: '/financeList', component: _import('finance/financeList'), name: 'financeList', meta: {title: '财务中心', isTab: true}},
		{path: '/message', component: _import('message/message'), name: 'message', meta: {title: '消息中心', isTab: true}},
		{path: '/taskConfig', component: _import('taskConfig/taskConfig'), name: 'taskConfig', meta: {title: '任务配置', isTab: true}},
		{path: '/bannerList', component: _import('banner/bannerList'), name: 'bannerList', meta: {title: '首页装修', isTab: true}},
		{path: '/mission', component: _import('mission/mission'), name: 'mission', meta: {title: '陪玩列表', isTab: true}},
		{path: '/system', component: _import('mission/system'), name: 'system', meta: {title: '系统任务', isTab: true}},
		{path: '/missionsye', component: _import('sysmission/missionsye'), name: 'missionsye', meta: {title: '活动派送', isTab: true}},
		{path: '/materialsList', component: _import('materials/materialsList'), name: 'materialsList', meta: {title: '帮助中心', isTab: true}},
		{path: '/missionAdd', component: _import('mission/missionAdd'), name: 'missionAdd', meta: {title: '发布任务', isTab: false}},
		{path: '/missionRedact',component: _import('sysmission/missionRedact'),name: 'missionRedact',meta: {title: '修改任务', isTab: false}},
		{path: '/userDetail', component: _import('user/userDetail'), name: 'userDetail', meta: {title: '用户详情', isTab: false}},
		{path: '/userDetail1', component: _import('user/userDetail1'), name: 'userDetail1', meta: {title: '用户详情', isTab: false}},
		{path: '/missionDetails',component: _import('mission/missionDetails'),name: 'missionDetails',meta: {title: '任务详情', isTab: false}},
		{path: '/fitmentList', component: _import('fitment/fitmentList'), name: 'fitmentList', meta: {title: '首页装修', isTab: false}},
		{path: '/integral', component: _import('integral/integral'), name: 'integral', meta: {title: '积分推送', isTab: true}},
		{path: '/integralDetail',component: _import('integral/integralDetail'),name: 'integralDetail',meta: {title: '活动详情', isTab: false}},
		{path: '/campus', component: _import('campus/campus'), name: 'campus', meta: {title: '片区列表', isTab: true}},
		{path: '/missionComplain',component: _import('mission/missionComplain'),name: 'missionComplain',meta: {title: '任务投诉', isTab: true}},
		{path: '/autonym', component: _import('autonym/autonym'), name: 'autonym', meta: {title: '用户认证', isTab: true}},
		{path: '/locality', component: _import('locality/locality'), name: 'locality', meta: {title: '活动管理', isTab: true}},
		{path: '/materialLink', component: _import('locality/materialLink'), name: 'materialLink', meta: {title: '素材链接', isTab: true}},
		{path: '/orderCenter',component: _import('orderCenter/orderCenter'),name: 'orderCenter',meta: {title: '订单中心',isTab: true}},
		{path: '/vueMchat',component: _import('vueMchat/vueMchat'),name: 'vueMchat',meta: {title: '聊天会话',isTab: true}},

		{path: '/vipPrivilege',component: _import('user/vipPrivilege'),name: 'vipPrivilege',meta: {title: '会员特权',isTab: true}},
		{path: '/app', component: _import('app/app'), name: 'app', meta: { title: '升级配置', isTab: true } },
		{ path: '/chatRecord',component: _import('chatRecord/chatRecord'),name: 'chatRecord',meta: {title: '聊天会话',isTab: true}},
		{path: '/userListRm', component: _import('regionalManager/userList'), name: 'userListRm', meta: { title: '用户中心', isTab: false } },
		{ path: '/updatePasswordRm',component: _import('regionalManager/updatePassword'),name: 'updatePasswordRm',meta: {title: '修改密码',isTab: false}},
		{ path: '/topicForum', component: _import('topicForum/topicForum'), name: 'topicForum', meta: {title: '话题论坛', isTab: true}},
		{ path: '/dynamic', component: _import('topicForum/dynamic'), name: 'dynamic', meta: {title: '动态管理', isTab: true}},
		{ path: '/deliciousFood', component: _import('topicForum/deliciousFood'), name: 'deliciousFood', meta: {title: '美食列表', isTab: true}},
		{ path: '/deliciousFoodGourmet', component: _import('topicForum/deliciousFoodGourmet'), name: 'deliciousFoodGourmet', meta: {title: '美食金句', isTab: true}},
		{ path: '/foodRecord', component: _import('topicForum/foodRecord'), name: 'foodRecord', meta: {title: '美食记录', isTab: true}},
		{path: '/coupon', component: _import('campus/coupon'), name: 'coupon', meta: {title: '优惠券配置', isTab: true}},
		{path: '/couponList', component: _import('campus/couponList'), name: 'couponList', meta: {title: '优惠券赠送列表', isTab: true}},


		{path: '/matching', component: _import('matching/matching'), name: 'matching', meta: {title: '报名记录', isTab: true}},
		{path: '/labourUnion', component: _import('labourUnion/labourUnion'), name: 'labourUnion', meta: {title: '公会管理', isTab: true}},
		{path: '/profitList', component: _import('labourUnion/profitList'), name: 'profitList', meta: {title: '公会收益统计', isTab: false}},
		{ path: '/comment', component: _import('comment/comment'), name: 'comment', meta: { title: '评价中心',isTab: true} },
		{ path: '/skynetCenter', component: _import('skynetCenter/skynetCenter'), name: 'skynetCenter', meta: { title: '天网中心',isTab: true} },
		{ path: '/top', component: _import('top/top'), name: 'top', meta: { title: '排行榜管理',isTab: true} },
		{path: '/activityType', component: _import('locality/activityType'), name: 'activityType', meta: {title: '活动类型', isTab: true}},
		{path: '/ongoingActivities', component: _import('locality/ongoingActivities'), name: 'ongoingActivities', meta: {title: '进行中活动', isTab: true}},
		{path: '/signIn', component: _import('matching/signIn'), name: 'signIn', meta: {title: '签到列表', isTab: true}},
		{path: '/shifuScheduling',component: _import('riderScheduling/shifuScheduling'),name: 'shifuScheduling',meta: {title: '活动地图', isTab: false}},

		{path: '/cityList', component: _import('locality/cityList'), name: 'cityList', meta: {title: '城市管理', isTab: true}},
		{path: '/activityAlbum', component: _import('matching/activityAlbum'), name: 'activityAlbum', meta: {title: '活动相册', isTab: true}},
		{path: '/messageZx', component: _import('message/messageZx'), name: 'messageZx', meta: {title: '注销信息', isTab: true}},
		{path: '/prohibitedAreas', component: _import('riderScheduling/prohibitedAreas'), name: 'prohibitedAreas', meta: {title: '电子围栏管理', isTab: true}},
		{path: '/riderSchedulingFw',component: _import('riderScheduling/riderSchedulingFw'),name: 'riderSchedulingFw',meta: {title: '围栏地图', isTab: false}},

		// 2023.10.17 猫和鼠活动5.0版本 新增 自营商城、店铺等
		{ path: '/classifyAdmin', component: _import('selfShop/classifyAdmin'), name: 'classifyAdmin', meta: { title: '商品分类',isTab: true} },
		{ path: '/orderAdmin', component: _import('selfShop/orderAdmin'), name: 'orderAdmin', meta: { title: '自营订单',isTab: true} },
		{ path: '/addressAamin', component: _import('selfShop/addressAamin'), name: 'addressAamin', meta: { title: '地址管理',isTab: true} },
		{ path: '/shopAdmin', component: _import('selfShop/shopAdmin'), name: 'shopAdmin', meta: { title: '商品管理',isTab: true} },
		{ path: '/fenxiaoOrder', component: _import('selfShop/fenxiaoOrder'), name: 'fenxiaoOrder', meta: { title: '分销订单',isTab: true}, },
		{ path: '/disposeOrder', component: _import('selfShop/disposeOrder'), name: 'disposeOrder', meta: { title: '待处理订单',isTab: true}, },
		{ path: '/shopConfig', component: _import('selfShop/shopConfig'), name: 'shopConfig', meta: { title: '自营商城配置',isTab: true} },
		{ path: '/shopPublish', component: _import('selfShop/shopPublish'), name: 'shopPublish', meta: { title: '发布商品',isTab: false} },
		{ path: '/shopAmend', component: _import('selfShop/shopAmend'), name: 'shopAmend', meta: { title: '修改商品',isTab: false} },
		{ path: '/specification', component: _import('selfShop/specification'), name: 'specification', meta: { title: '商品规格',isTab: true} },
		{ path: '/orderDetails', component: _import('selfShop/orderDetails'), name: 'orderDetails', meta: { title: '订单详情',isTab: false} },
		{ path: '/discuss', component: _import('selfShop/discuss'), name: 'discuss', meta: { title: '评价列表',isTab: true} },
		{ path: '/taskConfig1', component: _import('selfShop/taskConfig'), name: 'taskConfig1', meta: { title: '商城配置',isTab: true} },
		{ path: '/virtual', component: _import('virtual/virtual'), name: 'virtual', meta: { title: '虚拟商品',isTab: true} },
		{ path: '/virtualAmend', component: _import('virtual/virtualAmend'), name: 'virtualAmend', meta: { title: '兑换码列表',isTab: false} },
		{ path: '/integralist', component: _import('integral/integralist'), name: 'integralist', meta: { title: '积分商品',isTab: true} },
		{ path: '/intepublich', component: _import('integral/intepublich'), name: 'intepublich', meta: { title: '添加积分商品',isTab: false} },
		{ path: '/inteAmend', component: _import('integral/inteAmend'), name: 'inteAmend', meta: { title: '修改积分商品',isTab: false} },
		{ path: '/integral', component: _import('integral/integral'), name: 'integral', meta: { title: '积分推送',isTab: true} },
		{ path: '/integralDetail', component: _import('integral/integralDetail'), name: 'integralDetail', meta: { title: '活动详情',isTab: false} },
		{path: '/authentication', component: _import('authentication/authentication'), name: 'authentication', meta: {title: '认证审核', isTab: true}},
		{path: '/shopManage', component: _import('authentication/shopManage'), name: 'shopManage', meta: {title: '店铺管理', isTab: true}},
		{path: '/clubList', component: _import('authentication/clubList'), name: 'clubList', meta: {title: '俱乐部管理', isTab: true}},

		{path: '/numberTimes',component: _import('members/numberTimes'),name: 'numberTimes',meta: {title: '次数配置',isTab: true}},
		{path: '/memberDetails',component: _import('members/memberDetails'),name: 'memberDetails',meta: {title: '会员配置',isTab: true}},
    // 2024.03.21 新增 团购模块
    { path: '/merchantEnter', component: _import('groupPurchase/merchantEnter'), name: 'merchantEnter', meta: { title: '入驻申请',isTab: true} },
    { path: '/merchantList', component: _import('groupPurchase/merchantList'), name: 'merchantList', meta: { title: '团购商户',isTab: true} },
    { path: '/Storelist', component: _import('groupPurchase/Storelist'), name: 'Storelist', meta: { title: '门店列表',isTab: true} },
    { path: '/Storeadd', component: _import('groupPurchase/Storeadd'), name: 'Storeadd', meta: { title: '门店添加',isTab: true} },
    { path: '/Storeamend', component: _import('groupPurchase/Storeamend'), name: 'Storeamend', meta: { title: '门店修改',isTab: true} },
    { path: '/orderStore', component: _import('groupPurchase/orderStore'), name: 'orderStore', meta: { title: '门店订单',isTab: true} },
    { path: '/shopDetail', component: _import('groupPurchase/shopDetail'), name: 'shopDetail', meta: { title: '门店详情',isTab: true} },
    { path: '/shopAdminTg', component: _import('groupPurchase/shopAdmin'), name: 'shopAdminTg', meta: { title: '团购商品',isTab: true} },
    { path: '/shopPublishTg', component: _import('groupPurchase/shopPublish'), name: 'shopPublishTg', meta: { title: '发布商品',isTab: false} },
    { path: '/shopAmendTg', component: _import('groupPurchase/shopAmend'), name: 'shopAmendTg', meta: { title: '修改商品',isTab: false} },
    { path: '/orderAdminTg', component: _import('groupPurchase/orderAdmin'), name: 'orderAdminTg', meta: { title: '团购订单',isTab: true} },
    { path: '/groupOrderDetails', component: _import('groupPurchase/orderDetails'), name: 'groupOrderDetails', meta: { title: '订单详情',isTab: true} },
    { path: '/fenxiaoOrderTg', component: _import('groupPurchase/fenxiaoOrder'), name: 'fenxiaoOrderTg', meta: { title: '分销订单',isTab: true}, },
    { path: '/writeOff', component: _import('writeOff/writeOff'), name: 'writeOff', meta: { title: '团购核销',isTab: true} },
    { path: '/orderAdminIsshop', component: _import('groupPurchase/orderAdminIsshop'), name: 'orderAdminIsshop', meta: { title: '团购订单',isTab: false} },
    { path: '/shopAdminIsshop', component: _import('groupPurchase/shopAdminIsshop'), name: 'shopAdminIsshop', meta: { title: '团购商品',isTab: false} },
    { path: '/chatRecordList',component: _import('chatRecord/chatRecordList'),name: 'chatRecordList',meta: {title: '聊天记录',isTab: true}},
    {path: '/comments', component: _import('materials/comments'), name: 'comments', meta: {title: '动态评论库', isTab: true}},
    { path: '/commentTg', component: _import('groupPurchase/comment'), name: 'commentTg', meta: { title: '团购评价',isTab: true} },

    // 2024.02.12 搭子2.0新增
    {path: '/IntegralGoods', component: _import('integral/IntegralGoods'), name: 'IntegralGoods', meta: {title: '充值配置', isTab: true}},
    {path: '/exchangeList', component: _import('integral/exchangeList'), name: 'exchangeList', meta: {title: '充值记录', isTab: true}},
    {path: '/rewardList', component: _import('reward/rewardList'), name: 'rewardList', meta: {title: '打赏记录', isTab: true}},
    {path: '/rewardConfig', component: _import('reward/rewardConfig'), name: 'rewardConfig', meta: {title: '打赏配置', isTab: true}},
    {path: '/rewardGift', component: _import('reward/rewardGift'), name: 'rewardGift', meta: {title: '礼物管理', isTab: true}},
    {path: '/autonymType', component: _import('autonym/autonymType'), name: 'autonymType', meta: {title: '认证类型', isTab: true}},
    {path: '/autonymDr', component: _import('autonym/autonymDr'), name: 'autonymDr', meta: {title: '达人认证', isTab: true}},
    // 2024.05.14 面芽3.1 新增
    {path: '/classification', component: _import('groupChat/classification'), name: 'classification', meta: {title: '群组分类', isTab: true}},
    {path: '/groupChat', component: _import('groupChat/groupChat'), name: 'groupChat', meta: {title: '群组列表', isTab: true}},
    
    // 2024.05.27 新增
    {path: '/siteLogs', component: _import('logManagement/siteLogs'), name: 'siteLogs', meta: {title: '登录日志', isTab: true}},
    {path: '/operate', component: _import('logManagement/operate'), name: 'operate', meta: {title: '操作日志', isTab: true}},
    {path: '/abnormal', component: _import('logManagement/abnormal'), name: 'abnormal', meta: {title: '异常日志', isTab: true}},
    {path: '/searchTerms', component: _import('logManagement/searchTerms'), name: 'searchTerms', meta: {title: '搜索词记录', isTab: true}},
    {path: '/tickets', component: _import('taskConfig/tickets'), name: 'tickets', meta: {title: '门票记录', isTab: true}},
    {path: '/unlock', component: _import('groupChat/unlock'), name: 'unlock', meta: {title: '解锁列表', isTab: true}},
    // 2024.06.04 面芽3.2版本 新增
    
    {path: '/taskManagement', component: _import('taskConfig/taskManagement'), name: 'taskManagement', meta: {title: '任务管理', isTab: true}},
	{path: '/venue', component: _import('memorialHall/venue'), name: 'venue', meta: {title: '圈子管理', isTab: true}},
	 
	 // 2024.08.02 面芽3.3 版本新增
	{path: '/messageBoard', component: _import('authentication/messageBoard'), name: 'messageBoard', meta: {title: '留言板管理', isTab: true}},
	{path: '/orderTwo',component: _import('orderCenter/order'),name: 'orderTwo',meta: {title: '第三方订单',isTab: true}},
	 // 2024.09.09 交友 新增
	{path: '/userProfile', component: _import('autonym/userProfile'), name: 'userProfile', meta: {title: '交友列表', isTab: true}},
	{path: '/AddFriends', component: _import('autonym/AddFriends'), name: 'AddFriends', meta: {title: '好友申请', isTab: true}},
    {path: '/rewardxfbd', component: _import('reward/rewardxfbd'), name: 'rewardxfbd', meta: {title: '消费榜单', isTab: true}},
    {path: '/rewardsrbd', component: _import('reward/rewardsrbd'), name: 'rewardsrbd', meta: {title: '收入榜单', isTab: true}},
    {path: '/rewardphb', component: _import('reward/rewardphb'), name: 'rewardphb', meta: {title: '礼物榜单', isTab: true}},
    {path: '/appointmentVideo', component: _import('autonym/appointmentVideo'), name: 'appointmentVideo', meta: {title: '约会视频', isTab: true}},
	// 2024.10.14 视频交友 新增
	{ path: '/roomessage', component: _import('message/roomessage'), name: 'roomessage', meta: { title: '违规列表',isTab: true} },
	// 2025.02.17 新增
	{ path: '/chattingRoom', component: _import('chattingRoom/chattingRoom'), name: 'chattingRoom', meta: { title: '房间列表',isTab: true} },
	// 2025.03.10 国际版新增
	{path: '/language', component: _import('language/language'), name: 'language', meta: {title: '国际化配置', isTab: true}},
	{path: '/languagesConfig', component: _import('language/languagesConfig'), name: 'languagesConfig', meta: {title: '语种配置', isTab: true}},

	],
	beforeEnter (to, from, next) {
		let token = Vue.cookie.get('token')
		if (!token || !/\S/.test(token)) {
			clearLoginInfo()
			next({name: 'login'})
		}
		next()
	}
}

const router = new Router({
	mode: 'history', //  hash
	scrollBehavior: () => ({y: 0}),
	isAddDynamicMenuRoutes: false, // 是否已经添加动态(菜单)路由
	routes: globalRoutes.concat(mainRoutes)
})

router.beforeEach((to, from, next) => {
	let userId = Vue.cookie.get('userId')
	// 添加动态(菜单)路由
	// 1. 已经添加 or 全局路由, 直接访问
	// 2. 获取菜单列表, 添加并保存本地存储
	if (userId==''||router.options.isAddDynamicMenuRoutes || fnCurrentRouteType(to, globalRoutes) === 'global') {
		next()
	} else {
		http({
			url: http.adornUrl('sys/menu/nav'),
			method: 'get',
			params: http.adornParams()
		}).then(({data}) => {
			if (data && data.code === 0) {
				fnAddDynamicMenuRoutes(data.menuList)
				router.options.isAddDynamicMenuRoutes = true
				sessionStorage.setItem('menuList', JSON.stringify(data.menuList || '[]'))
				sessionStorage.setItem('permissions', JSON.stringify(data.permissions || '[]'))
				next({...to, replace: true})
			} else {
				sessionStorage.setItem('menuList', '[]')
				sessionStorage.setItem('permissions', '[]')
				next()
			}
		}).catch((e) => {
			console.log(`%c${e} 请求菜单列表和权限失败，跳转至登录页！！`, 'color:blue')
			router.push({name: 'login'})
		})
	}
})

/**
 * 判断当前路由类型, global: 全局路由, main: 主入口路由
 * @param {*} route 当前路由
 */
function fnCurrentRouteType (route, globalRoutes = []) {
	var temp = []
	for (var i = 0; i < globalRoutes.length; i++) {
		if (route.path === globalRoutes[i].path) {
			return 'global'
		} else if (globalRoutes[i].children && globalRoutes[i].children.length >= 1) {
			temp = temp.concat(globalRoutes[i].children)
		}
	}
	return temp.length >= 1 ? fnCurrentRouteType(route, temp) : 'main'
}

/**
 * 添加动态(菜单)路由
 * @param {*} menuList 菜单列表
 * @param {*} routes 递归创建的动态(菜单)路由
 */
function fnAddDynamicMenuRoutes (menuList = [], routes = []) {
	var temp = []
	for (var i = 0; i < menuList.length; i++) {
		if (menuList[i].list && menuList[i].list.length >= 1) {
			temp = temp.concat(menuList[i].list)
		} else if (menuList[i].url && /\S/.test(menuList[i].url)) {
			menuList[i].url = menuList[i].url.replace(/^\//, '')
			var route = {
				path: menuList[i].url.replace('/', '-'),
				component: null,
				name: menuList[i].url.replace('/', '-'),
				meta: {
					menuId: menuList[i].menuId,
					title: menuList[i].name,
					isDynamic: true,
					isTab: true,
					iframeUrl: ''
				}
			}
			// url以http[s]://开头, 通过iframe展示
			if (isURL(menuList[i].url)) {
				route['path'] = `i-${menuList[i].menuId}`
				route['name'] = `i-${menuList[i].menuId}`
				route['meta']['iframeUrl'] = menuList[i].url
			} else {
				try {
					route['component'] = _import(`modules/${menuList[i].url}`) || null
				} catch (e) {
				}
			}
			routes.push(route)
		}
	}
	if (temp.length >= 1) {
		fnAddDynamicMenuRoutes(temp, routes)
	} else {
		mainRoutes.name = 'main-dynamic'
		mainRoutes.children = routes
		router.addRoutes([
			mainRoutes,
			{path: '*', redirect: {name: '404'}}
		])
		sessionStorage.setItem('dynamicMenuRoutes', JSON.stringify(mainRoutes.children || '[]'))
		console.log('\n')
		console.log('%c!<-------------------- 动态(菜单)路由 s -------------------->', 'color:blue')
		console.log(mainRoutes.children)
		console.log('%c!<-------------------- 动态(菜单)路由 e -------------------->', 'color:blue')
	}
}

export default router
