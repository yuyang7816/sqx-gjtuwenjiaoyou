<template>
  <div class="nf-list-page">
    <div class="nf-page-hero">
      <span class="nf-page-hero__badge">虚拟商品</span>
      <h2 class="nf-page-hero__title">虚拟商品</h2>
      <p class="nf-page-hero__desc">管理虚拟商品库存与卡密，支持按标题筛选、补货与编辑操作</p>
    </div>

    <div class="nf-filter-card">
      <div class="nf-filter-card__head">
        <i class="el-icon-search"></i>
        <span>筛选条件</span>
      </div>
      <el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
        <el-form-item label="商品标题">
          <el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入商品标题"
            v-model="title"></el-input>
        </el-form-item>
        <el-form-item class="nf-filter-actions">
          <el-button size="mini" type="primary" icon="el-icon-search" @click="select">查询</el-button>
          <el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans">重置</el-button>
          <el-button size="mini" type="primary" icon="el-icon-refresh" @click="refresh">刷新</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="nf-table-card nf-table-card--last">
      <el-table v-loading="tableDataLoading" :data="tableData.content">
        <el-table-column prop="id" label="编号" width="80">
        </el-table-column>
        <el-table-column prop="coverImg" label="商品图片">
          <template slot-scope="scope">
            <img :src="scope.row.coverImg" alt="" class="nf-table-avatar" width="60" height="60">
          </template>
        </el-table-column>
        <el-table-column prop="title" label="商品标题" width="200">
        </el-table-column>
        <el-table-column prop="originalPrice" label="商品原价">
        </el-table-column>
        <el-table-column prop="price" label="商品价格">
        </el-table-column>
        <el-table-column prop="memberPrice" label="会员价格">
        </el-table-column>
        <el-table-column prop="virtualSum" label="虚拟商品总数">
        </el-table-column>
        <el-table-column prop="virtualCount" label="虚拟商品库存">
        </el-table-column>
        <el-table-column fixed="right" label="操作" width="150">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" :disabled="!isAuth('virtual:replen')"
              @click="program(scope.row)">补货
            </el-button>
            <el-button size="mini" type="primary" @click="compile(scope.row)">编辑
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="nf-pagination-wrap">
        <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[10, 15, 20, 25]" :page-size="size" :current-page="page"
          layout="total,sizes, prev, pager, next" :total="tableData.totalElements">
        </el-pagination>
      </div>
    </div>

    <!-- 补货 -->
    <el-dialog title="补货" :visible.sync="dialogFormVisible" center class="nf-virtual-dialog">
      <div class="nf-dialog-form">
        <div class="nf-dialog-form__row">
          <span class="nf-dialog-form__label">卡密链接：</span>
          <el-input class="nf-dialog-form__input" v-model="linkUrl" placeholder="请输入卡密链接"></el-input>
        </div>
        <div class="nf-dialog-form__row nf-dialog-form__row--textarea">
          <span class="nf-dialog-form__label">卡密内容：</span>
          <div class="nf-dialog-form__textarea-wrap">
            <el-input v-model="content" type="textarea" :rows="6" placeholder="请输入卡密内容"></el-input>
            <p class="nf-dialog-form__hint">*可以批量新增，每行一个，可以智能去重</p>
          </div>
        </div>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="programNoticeTo()">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
	export default {
        data() {
          return {
          size:10,
          page:1,
          title:'',
		  title1:'',
          linkUrl:'',
          content:'',
          goodsId:'',
          coverImg:'',
          type:'',
          status:0,
          formLabelWidth:'200px',
          tableDataLoading:false,
          dialogFormVisible:false,
          tableData:[],
        }
      },
      methods: {
        handleSizeChange(val) {
          this.size = val;
          this.shopSelect()
        },
        handleCurrentChange(val) {
          this.page = val;
          this.shopSelect()
        },
        //搜索
        select(){
           this.shopSelect()
        },
        // 重置
        cleans(){
          this.title = ''
          this.status = 0
          this.shopSelect()
        },
        // 刷新
        refresh(){
          this.shopSelect()
        },
        // 编辑
        compile(rows){
           this.$router.push({path: '/virtualAmend', query: {goodsId: rows.id}});
        },
        // 补货弹框
        program(row){
          this.dialogFormVisible = true
          this.title1 = row.title
          this.coverImg = row.coverImg
          this.goodsId = row.id
        },
        // 补货
        programNoticeTo(){
            let content = this.content.replace(/\r\n/g, ',').replace(/\n/g, ',').replace(/\s/g, ',')
			let cont = content.split(',')
			cont  = [...new Set(cont)]
			this.content = cont.join(',')
			if (this.linkUrl == '') {
              this.$notify({
                  title: '提示',
                  duration: 1800,
                  message: '请输入卡密链接',
                  type: 'warning'
              });
              return
          }
          if (this.content == '') {
              this.$notify({
                  title: '提示',
                  duration: 1800,
                  message: '请输入卡密内容',
                  type: 'warning'
              });
              return
          }
          this.$http({
            url: this.$http.adornUrl('selfGoodsVirtual/save'),
            method: 'post',
            data: this.$http.adornData({
            'title':this.title1,
            'content':this.content,
            'linkUrl':this.linkUrl,
            'goodsId':this.goodsId,
            'coverImg':this.coverImg,
            })
          }).then(({data}) => {
			  if(data.status==0){
				this.dialogFormVisible = false
				this.$message({
					message: data.data,
					type: 'success',
					duration: 3500,
					onClose: () => {
					 this.linkUrl = ''
					 this.content = ''	
					 this.shopSelect()
					}
				})  
			  }else{
				this.$message({
					message: data.data,
					type: 'error',
					duration: 3500,
					onClose: () => {
						this.linkUrl = ''
						this.content = ''
						this.shopSelect()
					}
				})  
			  }
           
          })
        },
        // 获取商品数据
        shopSelect () {
         let page = this.page-1
          let status = 0
          this.tableDataLoading = true
          this.$http({
           url: this.$http.adornUrl('goods/goodsList'),
           method: 'get',
           params: this.$http.adornParams({
            'page':page,
            'size':this.size,
            'title':this.title,
            'type':this.type,
            'isExpress':2,
            'status':status
           })
          }).then(({data}) => {
            this.tableDataLoading = false
            let returnData = data.data;
            this.tableData = returnData
          })
        },
      },
      mounted() {
        this.shopSelect()
      }
	  };
</script>

<style scoped="scoped">
  .nf-list-page {
    min-width: 0;
  }

  .nf-filter-input {
    width: 150px;
  }

  .nf-filter-actions .el-button + .el-button {
    margin-left: 8px !important;
    margin-top: 0 !important;
  }

  .nf-table-card--last {
    margin-bottom: 0;
  }

  .nf-table-avatar {
    width: 60px;
    height: 60px;
    object-fit: cover;
    border-radius: 6px;
    vertical-align: middle;
  }

  .nf-pagination-wrap {
    text-align: center;
    margin-top: 12px;
    padding-top: 12px;
    border-top: 1px solid var(--nf-border, #E8EAED);
  }

  .nf-dialog-form__row {
    display: flex;
    align-items: flex-start;
    margin-bottom: 16px;
  }

  .nf-dialog-form__row--textarea {
    align-items: flex-start;
  }

  .nf-dialog-form__label {
    flex: 0 0 200px;
    text-align: right;
    padding-right: 12px;
    line-height: 32px;
    font-size: 14px;
    color: var(--nf-text-regular, #606266);
  }

  .nf-dialog-form__row--textarea .nf-dialog-form__label {
    line-height: 32px;
  }

  .nf-dialog-form__input {
    flex: 1;
    max-width: 60%;
  }

  .nf-dialog-form__textarea-wrap {
    flex: 1;
    max-width: 60%;
  }

  .nf-dialog-form__hint {
    font-size: 13px;
    color: var(--nf-text-secondary, #999999);
    margin-top: 5px;
    line-height: 1.5;
  }
</style>
