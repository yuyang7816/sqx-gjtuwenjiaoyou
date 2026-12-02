<template>
  <aside class="site-sidebar site-sidebar--nf" :class="'site-sidebar--' + sidebarLayoutSkin">
    <div class="site-sidebar__head">
      <span class="nf-sidebar-badge">导航</span>
    </div>
    <div class="site-sidebar__inner">
      <el-menu
        :default-active="menuActiveName"
        :collapse="sidebarFold"
        :collapseTransition="false"
        class="site-sidebar__menu">
        <sub-menu
          v-for="menu in menuList"
          :key="menu.menuId"
          :menu="menu"
          :dynamicMenuRoutes="dynamicMenuRoutes">
        </sub-menu>
      </el-menu>
    </div>
    <div class="site-sidebar__foot">
      <span class="nf-sidebar-dot"></span>
      <span class="nf-sidebar-foot-text">管理系统</span>
    </div>
  </aside>
</template>

<script>
  import SubMenu from './main-sidebar-sub-menu'
  import { isURL } from '@/utils/validate'
  export default {
    data () {
      return {
        dynamicMenuRoutes: []
      }
    },
    components: {
      SubMenu
    },
    computed: {
      sidebarLayoutSkin: {
        get () { return this.$store.state.common.sidebarLayoutSkin }
      },
      sidebarFold: {
        get () { return this.$store.state.common.sidebarFold }
      },
      menuList: {
        get () { return this.$store.state.common.menuList },
        set (val) { this.$store.commit('common/updateMenuList', val) }
      },
      menuActiveName: {
        get () { return this.$store.state.common.menuActiveName },
        set (val) { this.$store.commit('common/updateMenuActiveName', val) }
      },
      mainTabs: {
        get () { return this.$store.state.common.mainTabs },
        set (val) { this.$store.commit('common/updateMainTabs', val) }
      },
      mainTabsActiveName: {
        get () { return this.$store.state.common.mainTabsActiveName },
        set (val) { this.$store.commit('common/updateMainTabsActiveName', val) }
      }
    },
    watch: {
      $route: 'routeHandle'
    },
    created () {
      this.menuList = JSON.parse(sessionStorage.getItem('menuList') || '[]')
      this.dynamicMenuRoutes = JSON.parse(sessionStorage.getItem('dynamicMenuRoutes') || '[]')
      this.routeHandle(this.$route)
    },
    methods: {
      findMenuIdInList (menuList, route) {
        if (!menuList || !menuList.length) return null
        for (var i = 0; i < menuList.length; i++) {
          var menu = menuList[i]
          if (menu.list && menu.list.length >= 1) {
            var found = this.findMenuIdInList(menu.list, route)
            if (found != null) return found
          } else if (menu.url) {
            var name = String(menu.url).replace(/^\//, '').replace('/', '-')
            if (name === route.name) {
              return menu.menuId
            }
          }
        }
        return null
      },
      resolveMenuId (route) {
        if (route.meta && route.meta.menuId != null && route.meta.menuId !== '') {
          return route.meta.menuId
        }
        var dyn = this.dynamicMenuRoutes.filter(item => item.name === route.name)[0]
        if (dyn && dyn.meta && dyn.meta.menuId != null && dyn.meta.menuId !== '') {
          return dyn.meta.menuId
        }
        var fromMenu = this.findMenuIdInList(this.menuList, route)
        if (fromMenu != null && fromMenu !== '') {
          return fromMenu
        }
        // 已由菜单点击写入的 menuActiveName 兜底，避免被 route.name 覆盖导致选中丢失
        if (this.menuActiveName) {
          return this.menuActiveName
        }
        return route.name
      },
      routeHandle (route) {
        if (route.meta.isTab) {
          var menuId = this.resolveMenuId(route)
          var tab = this.mainTabs.filter(item => item.name === route.name)[0]
          if (!tab) {
            if (route.meta.isDynamic) {
              route = this.dynamicMenuRoutes.filter(item => item.name === route.name)[0]
              if (!route) {
                return console.error('未能找到可用标签页!')
              }
              menuId = this.resolveMenuId(route)
            }
            tab = {
              menuId: menuId,
              name: route.name,
              title: route.meta.title,
              type: isURL(route.meta.iframeUrl) ? 'iframe' : 'module',
              iframeUrl: route.meta.iframeUrl || '',
              params: route.params,
              query: route.query
            }
            this.mainTabs = this.mainTabs.concat(tab)
          } else if (menuId != null && menuId !== '') {
            tab.menuId = menuId
          }
          this.menuActiveName = tab.menuId + ''
          this.mainTabsActiveName = tab.name
        }
      }
    }
  }
</script>
