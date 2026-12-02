<template>
  <div class="nf-list-page">
    <div class="nf-page-hero">
      <span class="nf-page-hero__badge">会员管理</span>
      <h2 class="nf-page-hero__title">会员特权</h2>
      <p class="nf-page-hero__desc">管理会员特权图标、名称与排序，支持新增、编辑与删除操作</p>
    </div>

    <div class="nf-filter-card">
      <div class="nf-filter-card__head">
        <i class="el-icon-setting"></i>
        <span>快捷操作</span>
      </div>
      <el-form :inline="true" class="nf-filter-form">
        <el-form-item class="nf-filter-actions">
          <el-button size="mini" type="primary" icon="el-icon-plus"
            :disabled="!isAuth('bannerList:add')" @click="addNotice">添加会员特权</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="nf-table-card nf-table-card--last">
      <el-table v-loading="tableDataLoading" :data="tableData.list">
        <el-table-column fixed prop="memberId" label="编号" width="80">
        </el-table-column>
        <el-table-column prop="memberImg" label="图片" width="100">
          <template slot-scope="scope">
            <img :src="scope.row.memberImg" alt="" class="nf-table-avatar" width="60" height="60" />
          </template>
        </el-table-column>
        <el-table-column prop="memberName" label="特权名称">
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="120">
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="200">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" :disabled="!isAuth('bannerList:update')"
              @click="amendBanner(scope.$index, scope.row)">修改
            </el-button>
            <el-button size="mini" type="danger" :disabled="!isAuth('bannerList:delete')" @click="deletes(scope.row)">删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="nf-pagination-wrap">
        <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
          layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
        </el-pagination>
      </div>
    </div>

    <el-dialog :title="title" :visible.sync="dialogFormVisible" center class="nf-vip-dialog">
      <div class="nf-dialog-form">
        <div class="nf-dialog-form__row nf-dialog-form__row--upload">
          <span class="nf-dialog-form__label">图片：</span>
          <div class="nf-dialog-form__upload">
            <el-upload
              class="avatar-uploader"
              v-model="memberImg"
              :action="$http.adornUrlUp('alioss/upload')"
              :show-file-list="false"
              :on-success="handleAvatarSuccess">
              <img v-if="memberImg" :src="memberImg" alt="" class="nf-dialog-form__preview" />
              <i v-else class="el-icon-plus nf-dialog-form__upload-icon"></i>
            </el-upload>
          </div>
        </div>
        <div class="nf-dialog-form__row">
          <span class="nf-dialog-form__label">名称：</span>
          <el-input class="nf-dialog-form__input" v-model="memberName" placeholder="请输入名称"></el-input>
        </div>
        <div class="nf-dialog-form__row">
          <span class="nf-dialog-form__label">排序：</span>
          <el-input class="nf-dialog-form__input" v-model="sort" placeholder="请输入排序"
            onkeyup="value=value.replace(/^(0+)|[^\d]+/g,'')"></el-input>
        </div>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="addNoticeTo()">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  export default {
    data() {
      return {
        page:1,
        limit:10,
        tableDataLoading: true,
        dialogFormVisible:false,
        tableData: [],
        memberName:'',
        memberImg:'',
        memberId:'',
        sort:'',
        title:'添加'
      }
    },
    methods: {
      // 获取数据列表
      dataSelect() {
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl('member/selectMemberPage'),
          method: 'get',
          params: this.$http.adornParams({
            'page': this.page,
            'limit': this.limit
          })
        }).then(({
          data
        }) => {
          if (data && data.code === 0) {
            console.log('会员列表',data)
            this.tableDataLoading = false
            let returnData = data.data;
            this.tableData = returnData;
          }

        })
      },
      //上传成功
      handleAvatarSuccess(file) {
      	this.memberImg= file.data
      },
      addNotice(){
      	this.dialogFormVisible = true
      },
      handleCurrentChange(val){
        this.page = val
        this.dataSelect()
      },
      handleSizeChange(val){
        this.limit = val
        this.dataSelect()
      },
      // 添加banner图
      addNoticeTo(){
      	if (this.memberImg == '') {
      	    this.$notify({
      	        title: '提示',
      	        duration: 1800,
      	        message: '请上传图片',
      	        type: 'warning'
      	    });
      	    return
      	}
      	if (this.memberName == '') {
      	    this.$notify({
      	        title: '提示',
      	        duration: 1800,
      	        message: '请输入名称',
      	        type: 'warning'
      	    });
      	    return
      	}
      	this.classify = 1
        if(this.title=='添加'){
          var url = 'member/insertMember'
        }else{
          var url = 'member/updateMember'
        }
      	this.$http({
      		url: this.$http.adornUrl(url),
      		method: 'post',
      		data: this.$http.adornData({
      			'memberImg':this.memberImg,
      			'memberId':this.memberId,
      			'memberName':this.memberName,
      			'sort':this.sort
      		})
      	}).then(({data}) => {
      		this.dialogFormVisible = false
      		this.$message({
      		  message: '操作成功',
      		  type: 'success',
      		  duration: 1500,
      		  onClose: () => {
      		  this.memberImg = ''
      			this.memberId = ''
      			this.memberName=''
      			this.sort = ''
            this.title ='添加'
      		  this.dataSelect()
      		  }
      		})
      	})
      },
      // 修改
      amendBanner(index,rows,a){
      	if(a==1){
      		this.pl = 1
      	}else{
      		this.pl = 0
      	}
      	this.dialogFormVisible = true
      	this.id = rows.id
      	this.memberImg = rows.memberImg
      	this.memberId = rows.memberId
      	this.sort = rows.sort
      	this.memberName = rows.memberName
        this.title = '修改'
      },
      // 修改
      amendNoticeTo(){
      	this.$http({
      	  url: this.$http.adornUrl(`?memberId=${this.memberId}&memberImg=${this.memberImg}&sort=${this.sort}&memberName=${this.memberName}`),
      	  method: 'post',
      	  data: this.$http.adornData({
      	  })
      	}).then(({data}) => {
      		this.dialogFormVisible = false
      	    this.$message({
      	      message: '操作成功',
      	      type: 'success',
      	      duration: 1500,
      	      onClose: () => {
      			  this.dataSelect()
      	      }
      	    })
      	})
      },
      //删除一级
      deletes(row) {
        let delid = row.memberId
        this.$confirm(`确定删除此条信息?`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$http({
            url: this.$http.adornUrl(`member/deleteMemberById/?memberId=${delid}`),
            method: 'post',
            data: this.$http.adornData({})
          }).then(({
            data
          }) => {
            this.$message({
              message: '删除成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.dataSelect()
              }
            })
          })
        }).catch(() => {})
      },
    },
    mounted() {
      this.dataSelect()
    }
  }
</script>

<style scoped="scoped">
  .nf-list-page {
    min-width: 0;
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

  .nf-dialog-form__row--upload {
    align-items: center;
  }

  .nf-dialog-form__label {
    flex: 0 0 200px;
    text-align: right;
    padding-right: 12px;
    line-height: 32px;
    font-size: 14px;
    color: var(--nf-text-regular, #606266);
  }

  .nf-dialog-form__row--upload .nf-dialog-form__label {
    line-height: 148px;
  }

  .nf-dialog-form__input {
    flex: 1;
    max-width: 50%;
  }

  .nf-dialog-form__upload {
    width: 148px;
    height: 148px;
    border: 1px dashed var(--nf-border, #c0ccda);
    border-radius: 6px;
    text-align: center;
    line-height: 148px;
    overflow: hidden;
    background: var(--nf-card-bg, #fff);
    transition: border-color 0.2s;
  }

  .nf-dialog-form__upload:hover {
    border-color: var(--nf-brand, #ff56b6);
  }

  .nf-dialog-form__preview {
    display: block;
    width: 148px;
    height: 148px;
    object-fit: cover;
    border-radius: 6px;
  }

  .nf-dialog-form__upload-icon {
    font-size: 28px;
    color: var(--nf-text-secondary, #8c939d);
  }
</style>
