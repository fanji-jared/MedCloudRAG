package com.qiwenshare.file.service;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.qiwenshare.common.util.DateUtil;
import com.qiwenshare.common.util.MimeUtils;
import com.qiwenshare.common.util.security.JwtUser;
import com.qiwenshare.common.util.security.SessionUtil;
import com.qiwenshare.file.api.IFiletransferService;
import com.qiwenshare.file.component.FileDealComp;
import com.qiwenshare.file.domain.*;
import com.qiwenshare.file.dto.file.DownloadFileDTO;
import com.qiwenshare.file.dto.file.PreviewDTO;
import com.qiwenshare.file.dto.file.UploadFileDTO;
import com.qiwenshare.file.io.QiwenFile;
import com.qiwenshare.file.client.RAGFlowApiClient;
import com.alibaba.fastjson2.JSONObject;
import com.qiwenshare.file.api.IUserFileService;
import com.qiwenshare.file.mapper.*;
import com.qiwenshare.file.util.QiwenFileUtil;
import com.qiwenshare.file.vo.file.UploadFileVo;
import com.qiwenshare.ufop.constant.StorageTypeEnum;
import com.qiwenshare.ufop.constant.UploadFileStatusEnum;
import com.qiwenshare.ufop.exception.operation.DownloadException;
import com.qiwenshare.ufop.exception.operation.UploadException;
import com.qiwenshare.ufop.factory.UFOPFactory;
import com.qiwenshare.ufop.operation.delete.Deleter;
import com.qiwenshare.ufop.operation.delete.domain.DeleteFile;
import com.qiwenshare.ufop.operation.download.Downloader;
import com.qiwenshare.ufop.operation.download.domain.DownloadFile;
import com.qiwenshare.ufop.operation.preview.Previewer;
import com.qiwenshare.ufop.operation.preview.domain.PreviewFile;
import com.qiwenshare.ufop.operation.upload.Uploader;
import com.qiwenshare.ufop.operation.upload.domain.UploadFile;
import com.qiwenshare.ufop.operation.upload.domain.UploadFileResult;
import com.qiwenshare.ufop.util.UFOPUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import java.util.zip.Adler32;
import java.util.zip.CheckedOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Slf4j
@Service
@Transactional(rollbackFor=Exception.class)
public class FiletransferService implements IFiletransferService {

    @Resource
    FileMapper fileMapper;

    @Resource
    UserFileMapper userFileMapper;

    @Resource
    UFOPFactory ufopFactory;
    @Resource
    FileDealComp fileDealComp;
    @Resource
    UploadTaskDetailMapper uploadTaskDetailMapper;
    @Resource
    UploadTaskMapper uploadTaskMapper;
    @Resource
    ImageMapper imageMapper;

    @Resource
    PictureFileMapper pictureFileMapper;

    @Resource
    SystemConfigService systemConfigService;

    @Resource
    UnifiedStorageService unifiedStorageService;

    @Resource
    RAGFlowApiClient ragflowApiClient;

    @Resource
    IUserFileService userFileService;

    public static Executor exec = Executors.newFixedThreadPool(20);

    @Override
    public UploadFileVo uploadFileSpeed(UploadFileDTO uploadFileDTO) {
        UploadFileVo uploadFileVo = new UploadFileVo();
        Map<String, Object> param = new HashMap<>();
        param.put("identifier", uploadFileDTO.getIdentifier());
        List<FileBean> list = fileMapper.selectByMap(param);

        String filePath = uploadFileDTO.getFilePath();
        String relativePath = uploadFileDTO.getRelativePath();
        QiwenFile qiwenFile = null;
        if (relativePath.contains("/")) {
            qiwenFile = new QiwenFile(filePath, relativePath, false);
        } else {
            qiwenFile = new QiwenFile(filePath, uploadFileDTO.getFilename(), false);
        }

        if (list != null && !list.isEmpty()) {
            FileBean file = list.get(0);
            UserFile userFile = new UserFile(qiwenFile, SessionUtil.getUserId(), file.getFileId());

            try {
                userFileMapper.insert(userFile);
                fileDealComp.uploadESByUserFileId(userFile.getUserFileId());
            } catch (Exception e) {
                log.warn("极速上传文件冲突重命名处理: {}", JSON.toJSONString(userFile));

            }

            if (relativePath.contains("/")) {
                QiwenFile finalQiwenFile = qiwenFile;
                exec.execute(()->{
                    fileDealComp.restoreParentFilePath(finalQiwenFile, SessionUtil.getUserId());
                });

            }

            uploadFileVo.setSkipUpload(true);
        } else {
            uploadFileVo.setSkipUpload(false);

            List<Integer> uploaded = uploadTaskDetailMapper.selectUploadedChunkNumList(uploadFileDTO.getIdentifier());
            if (uploaded != null && !uploaded.isEmpty()) {
                uploadFileVo.setUploaded(uploaded);
            } else {

                LambdaQueryWrapper<UploadTask> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                lambdaQueryWrapper.eq(UploadTask::getIdentifier, uploadFileDTO.getIdentifier());
                List<UploadTask> rslist = uploadTaskMapper.selectList(lambdaQueryWrapper);
                if (rslist == null || rslist.isEmpty()) {
                    UploadTask uploadTask = new UploadTask();
                    uploadTask.setIdentifier(uploadFileDTO.getIdentifier());
                    uploadTask.setUploadTime(DateUtil.getCurrentTime());
                    uploadTask.setUploadStatus(UploadFileStatusEnum.UNCOMPLATE.getCode());
                    uploadTask.setFileName(qiwenFile.getNameNotExtend());
                    uploadTask.setFilePath(qiwenFile.getParent());
                    uploadTask.setExtendName(qiwenFile.getExtendName());
                    uploadTask.setUserId(SessionUtil.getUserId());
                    uploadTaskMapper.insert(uploadTask);
                }
            }

        }
        return uploadFileVo;
    }

    @Override
    public void uploadFile(HttpServletRequest request, UploadFileDTO uploadFileDto, String userId) {

        long maxUploadSizeMB = getMaxUploadSizeMB();
        long maxUploadSizeBytes = maxUploadSizeMB * 1024 * 1024;
        if (uploadFileDto.getTotalSize() > maxUploadSizeBytes) {
            throw new UploadException("文件大小超过限制，最大允许 " + maxUploadSizeMB + " MB");
        }

        UploadFile uploadFile = new UploadFile();
        uploadFile.setChunkNumber(uploadFileDto.getChunkNumber());
        uploadFile.setChunkSize(uploadFileDto.getChunkSize());
        uploadFile.setTotalChunks(uploadFileDto.getTotalChunks());
        uploadFile.setIdentifier(uploadFileDto.getIdentifier());
        uploadFile.setTotalSize(uploadFileDto.getTotalSize());
        uploadFile.setCurrentChunkSize(uploadFileDto.getCurrentChunkSize());

        Uploader uploader = ufopFactory.getUploader();
        if (uploader == null) {
            log.error("上传失败，请检查storageType是否配置正确");
            throw new UploadException("上传失败");
        }
        List<UploadFileResult> uploadFileResultList;
        try {
            uploadFileResultList = uploader.upload(request, uploadFile);
        } catch (Exception e) {
            log.error("上传失败，请检查UFOP连接配置是否正确");
            throw new UploadException("上传失败", e);
        }
        for (int i = 0; i < uploadFileResultList.size(); i++){
            UploadFileResult uploadFileResult = uploadFileResultList.get(i);
            String relativePath = uploadFileDto.getRelativePath();
            QiwenFile qiwenFile = null;
            if (relativePath.contains("/")) {
                qiwenFile = new QiwenFile(uploadFileDto.getFilePath(), relativePath, false);
            } else {
                qiwenFile = new QiwenFile(uploadFileDto.getFilePath(), uploadFileDto.getFilename(), false);
            }

            if (UploadFileStatusEnum.SUCCESS.equals(uploadFileResult.getStatus())){
                String tempPath = uploadFileResult.getFileUrl();
                String userFileId = cn.hutool.core.util.IdUtil.getSnowflakeNextIdStr();
                String fileName = qiwenFile.getNameNotExtend() + "." + qiwenFile.getExtendName();
                
                String ragflowParentId = null;
                try {
                    ragflowParentId = getOrCreateRagflowParentId(uploadFileDto.getFilePath(), userId);
                } catch (Exception e) {
                    log.warn("获取RAGFlow父文件夹ID失败，将使用默认路径: {}", e.getMessage());
                }
                if (ragflowParentId == null || ragflowParentId.isEmpty()) {
                    ragflowParentId = "default";
                }
                String location = fileName;
                int counter = 0;
                while (unifiedStorageService.fileExists("files/" + ragflowParentId + "/" + location)) {
                    counter++;
                    location = qiwenFile.getNameNotExtend() + "_" + counter + "." + qiwenFile.getExtendName();
                }
                String newPath = "files/" + ragflowParentId + "/" + location;

                try {
                    unifiedStorageService.moveFile(tempPath, newPath);
                    log.info("文件移动到统一路径: {} -> {}", tempPath, newPath);
                } catch (Exception e) {
                    log.error("文件移动失败，使用原路径: {}", tempPath, e);
                    newPath = tempPath;
                }

                FileBean fileBean = new FileBean();
                fileBean.setFileId(cn.hutool.core.util.IdUtil.getSnowflakeNextIdStr());
                fileBean.setFileUrl(newPath);
                fileBean.setFileSize(uploadFileResult.getFileSize());
                fileBean.setFileStatus(1);
                fileBean.setStorageType(2);
                fileBean.setIdentifier(uploadFileResult.getIdentifier());
                fileBean.setCreateTime(com.qiwenshare.common.util.DateUtil.getCurrentTime());
                fileBean.setCreateUserId(userId);

                try {
                    fileMapper.insert(fileBean);
                } catch (Exception e) {
                    log.warn("identifier Duplicate: {}", fileBean.getIdentifier());
                    fileBean = fileMapper.selectOne(new QueryWrapper<FileBean>().lambda().eq(FileBean::getIdentifier, fileBean.getIdentifier()));
                }

                UserFile userFile = new UserFile(qiwenFile, userId, fileBean.getFileId());
                userFile.setUserFileId(userFileId);
                userFile.setRagflowParentId(ragflowParentId);

                try {
                    userFileMapper.insert(userFile);
                    fileDealComp.uploadESByUserFileId(userFile.getUserFileId());
                    
                    String ragflowLocation = "files/" + ragflowParentId + "/" + location;
                    try {
                        ragflowApiClient.createRagflowFileRecord(
                            fileName, 
                            ragflowLocation, 
                            ragflowParentId, 
                            userId, 
                            uploadFileResult.getFileSize(), 
                            qiwenFile.getExtendName()
                        );
                    } catch (Exception ragflowEx) {
                        log.warn("同步RAGFlow文件记录失败，不影响上传: {}", ragflowEx.getMessage());
                    }
                } catch (Exception e) {
                    UserFile userFile1 = userFileMapper.selectOne(new QueryWrapper<UserFile>().lambda()
                            .eq(UserFile::getUserId, userFile.getUserId())
                            .eq(UserFile::getFilePath, userFile.getFilePath())
                            .eq(UserFile::getFileName, userFile.getFileName())
                            .eq(UserFile::getExtendName, userFile.getExtendName())
                            .eq(UserFile::getDeleteFlag, userFile.getDeleteFlag())
                            .eq(UserFile::getIsDir, userFile.getIsDir()));
                    FileBean file1 = fileMapper.selectById(userFile1.getFileId());
                    if (!StringUtils.equals(fileBean.getIdentifier(), file1.getIdentifier())) {
                        log.warn("文件冲突重命名处理: {}", JSON.toJSONString(userFile1));
                        String fileNames = fileDealComp.getRepeatFileName(userFile, userFile.getFilePath());
                        userFile.setFileName(fileNames);
                        userFileMapper.insert(userFile);
                        fileDealComp.uploadESByUserFileId(userFile.getUserFileId());
                    }
                }


                if (relativePath.contains("/")) {
                    QiwenFile finalQiwenFile = qiwenFile;
                    exec.execute(()->{
                        fileDealComp.restoreParentFilePath(finalQiwenFile, userId);
                    });

                }

                LambdaQueryWrapper<UploadTaskDetail> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                lambdaQueryWrapper.eq(UploadTaskDetail::getIdentifier, uploadFileDto.getIdentifier());
                uploadTaskDetailMapper.delete(lambdaQueryWrapper);

                LambdaUpdateWrapper<UploadTask> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                lambdaUpdateWrapper.set(UploadTask::getUploadStatus, UploadFileStatusEnum.SUCCESS.getCode())
                        .eq(UploadTask::getIdentifier, uploadFileDto.getIdentifier());
                uploadTaskMapper.update(null, lambdaUpdateWrapper);


                try {
                    if (UFOPUtils.isImageFile(uploadFileResult.getExtendName())) {
                        BufferedImage src = uploadFileResult.getBufferedImage();
                        Image image = new Image();
                        image.setImageWidth(src.getWidth());
                        image.setImageHeight(src.getHeight());
                        image.setFileId(fileBean.getFileId());
                        imageMapper.insert(image);
                    }
                } catch (Exception e) {
                    log.error("生成图片缩略图失败！", e);
                }

                fileDealComp.parseMusicFile(uploadFileResult.getExtendName(), uploadFileResult.getStorageType().getCode(), uploadFileResult.getFileUrl(), fileBean.getFileId());

            } else if (UploadFileStatusEnum.UNCOMPLATE.equals(uploadFileResult.getStatus())) {
                UploadTaskDetail uploadTaskDetail = new UploadTaskDetail();
                uploadTaskDetail.setFilePath(qiwenFile.getParent());
                uploadTaskDetail.setFilename(qiwenFile.getNameNotExtend());
                uploadTaskDetail.setChunkNumber(uploadFileDto.getChunkNumber());
                uploadTaskDetail.setChunkSize((int)uploadFileDto.getChunkSize());
                uploadTaskDetail.setRelativePath(uploadFileDto.getRelativePath());
                uploadTaskDetail.setTotalChunks(uploadFileDto.getTotalChunks());
                uploadTaskDetail.setTotalSize((int)uploadFileDto.getTotalSize());
                uploadTaskDetail.setIdentifier(uploadFileDto.getIdentifier());
                uploadTaskDetailMapper.insert(uploadTaskDetail);

            } else if (UploadFileStatusEnum.FAIL.equals(uploadFileResult.getStatus())) {
                LambdaQueryWrapper<UploadTaskDetail> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                lambdaQueryWrapper.eq(UploadTaskDetail::getIdentifier, uploadFileDto.getIdentifier());
                uploadTaskDetailMapper.delete(lambdaQueryWrapper);

                LambdaUpdateWrapper<UploadTask> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                lambdaUpdateWrapper.set(UploadTask::getUploadStatus, UploadFileStatusEnum.FAIL.getCode())
                        .eq(UploadTask::getIdentifier, uploadFileDto.getIdentifier());
                uploadTaskMapper.update(null, lambdaUpdateWrapper);
            }
        }

    }


    private String formatChatset(String str) {
        if (str == null) {
            return "";
        }
        if (java.nio.charset.Charset.forName("ISO-8859-1").newEncoder().canEncode(str)) {
            byte[] bytes = str.getBytes(StandardCharsets.ISO_8859_1);
            return new String(bytes, Charset.forName("GBK"));
        }
        return str;
    }

    @Override
    public void downloadFile(HttpServletResponse httpServletResponse, DownloadFileDTO downloadFileDTO) {
        UserFile userFile = userFileMapper.selectById(downloadFileDTO.getUserFileId());

        if (userFile.isFile()) {

            FileBean fileBean = fileMapper.selectById(userFile.getFileId());
            String fileUrl = fileBean.getFileUrl();

            if (fileUrl != null && fileUrl.startsWith(unifiedStorageService.getPrefixPath() + "/")) {
                try {
                    InputStream inputStream = unifiedStorageService.downloadFile(fileUrl);
                    httpServletResponse.setContentLengthLong(fileBean.getFileSize());
                    httpServletResponse.setContentType("application/octet-stream");
                    String fileName = userFile.getFileName() + "." + userFile.getExtendName();
                    httpServletResponse.setHeader("Content-Disposition", "attachment; filename=" + fileName);
                    IOUtils.copy(inputStream, httpServletResponse.getOutputStream());
                    inputStream.close();
                    log.info("使用统一存储服务下载文件: {}", fileUrl);
                    return;
                } catch (Exception e) {
                    log.error("统一存储服务下载文件失败，尝试使用UFOP: {}", fileUrl, e);
                }
            }

            Downloader downloader = ufopFactory.getDownloader(fileBean.getStorageType());
            if (downloader == null) {
                log.error("下载失败，文件存储类型不支持下载，storageType:{}", fileBean.getStorageType());
                throw new DownloadException("下载失败");
            }
            DownloadFile downloadFile = new DownloadFile();

            downloadFile.setFileUrl(fileUrl);
            httpServletResponse.setContentLengthLong(fileBean.getFileSize());
            downloader.download(httpServletResponse, downloadFile);
        } else {

            QiwenFile qiwenFile = new QiwenFile(userFile.getFilePath(), userFile.getFileName(), true);
            List<UserFile> userFileList = userFileMapper.selectUserFileByLikeRightFilePath(qiwenFile.getPath() , userFile.getUserId());
            List<String> userFileIds = userFileList.stream().map(UserFile::getUserFileId).collect(Collectors.toList());

            downloadUserFileList(httpServletResponse, userFile.getFilePath(), userFile.getFileName(), userFileIds);
        }
    }

    @Override
    public void downloadUserFileList(HttpServletResponse httpServletResponse, String filePath, String fileName, List<String> userFileIds) {
        String staticPath = UFOPUtils.getStaticPath();
        String tempPath = staticPath + "temp" + File.separator;
        File tempDirFile = new File(tempPath);
        if (!tempDirFile.exists()) {
            tempDirFile.mkdirs();
        }

        FileOutputStream f = null;
        try {
            f = new FileOutputStream(tempPath + fileName + ".zip");
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        CheckedOutputStream csum = new CheckedOutputStream(f, new Adler32());
        ZipOutputStream zos = new ZipOutputStream(csum);
        BufferedOutputStream out = new BufferedOutputStream(zos);

        try {
            for (String userFileId : userFileIds) {
                UserFile userFile1 = userFileMapper.selectById(userFileId);
                if (userFile1.isFile()) {
                    FileBean fileBean = fileMapper.selectById(userFile1.getFileId());
                    Downloader downloader = ufopFactory.getDownloader(fileBean.getStorageType());
                    if (downloader == null) {
                        log.error("下载失败，文件存储类型不支持下载，storageType:{}", fileBean.getStorageType());
                        throw new UploadException("下载失败");
                    }
                    DownloadFile downloadFile = new DownloadFile();
                    downloadFile.setFileUrl(fileBean.getFileUrl());
                    InputStream inputStream = downloader.getInputStream(downloadFile);
                    BufferedInputStream bis = new BufferedInputStream(inputStream);
                    try {
                        QiwenFile qiwenFile = new QiwenFile(StrUtil.removePrefix(userFile1.getFilePath(), filePath), userFile1.getFileName() + "." + userFile1.getExtendName(), false);
                        zos.putNextEntry(new ZipEntry(qiwenFile.getPath()));

                        byte[] buffer = new byte[1024];
                        int i = bis.read(buffer);
                        while (i != -1) {
                            out.write(buffer, 0, i);
                            i = bis.read(buffer);
                        }
                    } catch (IOException e) {
                        log.error("" + e);
                        e.printStackTrace();
                    } finally {
                        IOUtils.closeQuietly(bis);
                        try {
                            out.flush();
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                } else {
                    QiwenFile qiwenFile = new QiwenFile(StrUtil.removePrefix(userFile1.getFilePath(), filePath), userFile1.getFileName(), true);
                    // 空文件夹的处理
                    zos.putNextEntry(new ZipEntry(qiwenFile.getPath() + QiwenFile.separator));
                    // 没有文件，不需要文件的copy
                    zos.closeEntry();
                }
            }

        } catch (Exception e) {
            log.error("压缩过程中出现异常:"+ e);
        } finally {
            try {
                out.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        String zipPath = "";
        try {
            Downloader downloader = ufopFactory.getDownloader(StorageTypeEnum.LOCAL.getCode());
            DownloadFile downloadFile = new DownloadFile();
            downloadFile.setFileUrl("temp" + File.separator + fileName + ".zip");
            File tempFile = new File(UFOPUtils.getStaticPath() + downloadFile.getFileUrl());
            httpServletResponse.setContentLengthLong(tempFile.length());
            downloader.download(httpServletResponse, downloadFile);
            zipPath = UFOPUtils.getStaticPath() + "temp" + File.separator + fileName + ".zip";
        } catch (Exception e) {
            //org.apache.catalina.connector.ClientAbortException: java.io.IOException: Connection reset by peer
            if (e.getMessage().contains("ClientAbortException")) {
                //该异常忽略不做处理
            } else {
                log.error("下传zip文件出现异常：{}", e.getMessage());
            }

        } finally {
            File file = new File(zipPath);
            if (file.exists()) {
                file.delete();
            }
        }
    }

    @Override
    public void previewFile(HttpServletResponse httpServletResponse, PreviewDTO previewDTO) {
        UserFile userFile = userFileMapper.selectById(previewDTO.getUserFileId());
        FileBean fileBean = fileMapper.selectById(userFile.getFileId());
        String fileUrl = fileBean.getFileUrl();

        if (fileUrl != null && fileUrl.startsWith(unifiedStorageService.getPrefixPath() + "/")) {
            try {
                InputStream inputStream = unifiedStorageService.downloadFile(fileUrl);
                if ("true".equals(previewDTO.getIsMin())) {
                    BufferedImage originalImage = javax.imageio.ImageIO.read(inputStream);
                    if (originalImage != null) {
                        int width = 150;
                        int height = 150;
                        BufferedImage thumbnail = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
                        java.awt.Graphics2D g = thumbnail.createGraphics();
                        g.drawImage(originalImage, 0, 0, width, height, null);
                        g.dispose();
                        javax.imageio.ImageIO.write(thumbnail, "jpg", httpServletResponse.getOutputStream());
                    }
                } else {
                    IOUtils.copy(inputStream, httpServletResponse.getOutputStream());
                }
                inputStream.close();
                log.info("使用统一存储服务预览文件: {}", fileUrl);
                return;
            } catch (Exception e) {
                log.error("统一存储服务预览文件失败，尝试使用UFOP: {}", fileUrl, e);
            }
        }

        Previewer previewer = ufopFactory.getPreviewer(fileBean.getStorageType());
        if (previewer == null) {
            log.error("预览失败，文件存储类型不支持预览，storageType:{}", fileBean.getStorageType());
            throw new UploadException("预览失败");
        }
        PreviewFile previewFile = new PreviewFile();
        previewFile.setFileUrl(fileUrl);
        try {
            if ("true".equals(previewDTO.getIsMin())) {
                previewer.imageThumbnailPreview(httpServletResponse, previewFile);
            } else {
                previewer.imageOriginalPreview(httpServletResponse, previewFile);
            }
        } catch (Exception e){
                //org.apache.catalina.connector.ClientAbortException: java.io.IOException: 你的主机中的软件中止了一个已建立的连接。
                if (e.getMessage().contains("ClientAbortException")) {
                //该异常忽略不做处理
            } else {
                log.error("预览文件出现异常：{}", e.getMessage());
            }

        }

    }

    @Override
    public void previewPictureFile(HttpServletResponse httpServletResponse, PreviewDTO previewDTO) {
        byte[] bytesUrl = Base64.getDecoder().decode(previewDTO.getUrl());
        PictureFile pictureFile = new PictureFile();
        pictureFile.setFileUrl(new String(bytesUrl));
        pictureFile = pictureFileMapper.selectOne(new QueryWrapper<>(pictureFile));
        Previewer previewer = ufopFactory.getPreviewer(pictureFile.getStorageType());
        if (previewer == null) {
            log.error("预览失败，文件存储类型不支持预览，storageType:{}", pictureFile.getStorageType());
            throw new UploadException("预览失败");
        }
        PreviewFile previewFile = new PreviewFile();
        previewFile.setFileUrl(pictureFile.getFileUrl());
//        previewFile.setFileSize(pictureFile.getFileSize());
        try {

            String mime= MimeUtils.getMime(pictureFile.getExtendName());
            httpServletResponse.setHeader("Content-Type", mime);

            String fileName = pictureFile.getFileName() + "." + pictureFile.getExtendName();
            try {
                fileName = new String(fileName.getBytes("utf-8"), "ISO-8859-1");
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }

            httpServletResponse.addHeader("Content-Disposition", "fileName=" + fileName);// 设置文件名

            previewer.imageOriginalPreview(httpServletResponse, previewFile);
        } catch (Exception e){
            //org.apache.catalina.connector.ClientAbortException: java.io.IOException: 你的主机中的软件中止了一个已建立的连接。
            if (e.getMessage().contains("ClientAbortException")) {
                //该异常忽略不做处理
            } else {
                log.error("预览文件出现异常：{}", e.getMessage());
            }

        }
    }

    @Override
    public void deleteFile(FileBean fileBean) {
        String fileUrl = fileBean.getFileUrl();
        if (fileUrl != null && fileUrl.startsWith(unifiedStorageService.getPrefixPath() + "/")) {
            try {
                unifiedStorageService.deleteFile(fileUrl);
                log.info("使用统一存储服务删除文件: {}", fileUrl);
            } catch (Exception e) {
                log.error("统一存储服务删除文件失败，尝试使用UFOP: {}", fileUrl, e);
                Deleter deleter = ufopFactory.getDeleter(fileBean.getStorageType());
                DeleteFile deleteFile = new DeleteFile();
                deleteFile.setFileUrl(fileUrl);
                deleter.delete(deleteFile);
            }
        } else {
            Deleter deleter = ufopFactory.getDeleter(fileBean.getStorageType());
            DeleteFile deleteFile = new DeleteFile();
            deleteFile.setFileUrl(fileUrl);
            deleter.delete(deleteFile);
        }
    }



    @Override
    public Long selectStorageSizeByUserId(String userId){
        return userFileMapper.selectStorageSizeByUserId(userId);
    }

    private String getOrCreateRagflowParentId(String filePath, String userId) {
        log.info("getOrCreateRagflowParentId 开始: filePath={}, userId={}", filePath, userId);
        
        UserFile rootFolder = getRootFolder(userId);
        log.info("getRootFolder 结果: {}", rootFolder != null ? "找到根文件夹" : "未找到根文件夹");
        
        String currentRagflowParentId = null;
        
        if (rootFolder != null && rootFolder.getRagflowParentId() != null) {
            currentRagflowParentId = rootFolder.getRagflowParentId();
            log.info("使用缓存的 RAGFlow 根文件夹 ID: {}", currentRagflowParentId);
        } else {
            log.info("调用 ragflowApiClient.getRagflowRootFolderId()...");
            currentRagflowParentId = ragflowApiClient.getRagflowRootFolderId();
            log.info("RAGFlow 根文件夹 ID 查询结果: {}", currentRagflowParentId);
            
            if (currentRagflowParentId != null && rootFolder != null) {
                rootFolder.setRagflowParentId(currentRagflowParentId);
                rootFolder.setRagflowFileId(currentRagflowParentId);
                userFileMapper.updateById(rootFolder);
                log.info("更新根文件夹的 RAGFlow ID: {}", currentRagflowParentId);
            }
            if (currentRagflowParentId == null) {
                log.error("无法获取 RAGFlow 根文件夹 ID，请确保 RAGFlow 服务正常运行");
                throw new RuntimeException("无法连接到 RAGFlow 服务，请检查 RAGFlow 是否正常运行");
            }
        }
        
        if (filePath == null || filePath.isEmpty() || "/".equals(filePath)) {
            log.info("根目录上传，返回 RAGFlow 根文件夹 ID: {}", currentRagflowParentId);
            return currentRagflowParentId;
        }
        
        String currentPath = "";
        String[] pathParts = filePath.split("/");
        for (String folderName : pathParts) {
            if (folderName.isEmpty()) continue;
            
            currentPath = currentPath.isEmpty() ? "/" + folderName : currentPath + "/" + folderName;
            
            UserFile folder = userFileMapper.selectOne(new LambdaQueryWrapper<UserFile>()
                    .eq(UserFile::getUserId, userId)
                    .eq(UserFile::getFilePath, currentPath.substring(0, currentPath.lastIndexOf(folderName)))
                    .eq(UserFile::getFileName, folderName)
                    .eq(UserFile::getIsDir, 1)
                    .eq(UserFile::getDeleteFlag, 0));
            
            if (folder != null && folder.getRagflowParentId() != null) {
                currentRagflowParentId = folder.getRagflowParentId();
            } else {
                String existingFolderId = ragflowApiClient.findRagflowFolder(folderName, currentRagflowParentId);
                
                if (existingFolderId != null) {
                    currentRagflowParentId = existingFolderId;
                    if (folder != null) {
                        folder.setRagflowParentId(existingFolderId);
                        folder.setRagflowFileId(existingFolderId);
                        userFileMapper.updateById(folder);
                    }
                } else {
                    String newRagflowFolderId = ragflowApiClient.createRagflowFolder(folderName, currentRagflowParentId);
                    if (newRagflowFolderId != null) {
                        currentRagflowParentId = newRagflowFolderId;
                        if (folder != null) {
                            folder.setRagflowParentId(newRagflowFolderId);
                            folder.setRagflowFileId(newRagflowFolderId);
                            userFileMapper.updateById(folder);
                        }
                    }
                }
            }
        }
        
        return currentRagflowParentId;
    }

    private UserFile getRootFolder(String userId) {
        return userFileMapper.selectOne(new LambdaQueryWrapper<UserFile>()
                .eq(UserFile::getUserId, userId)
                .eq(UserFile::getFilePath, "/")
                .eq(UserFile::getIsDir, 1)
                .eq(UserFile::getDeleteFlag, 0));
    }

    private long getMaxUploadSizeMB() {
        try {
            String maxSize = systemConfigService.getConfigValue("system", "maxUploadSizeMB");
            if (maxSize != null && !maxSize.isEmpty()) {
                return Long.parseLong(maxSize);
            }
        } catch (Exception e) {
            log.warn("读取最大上传文件大小配置失败，使用默认值 100MB", e);
        }
        return 100;
    }
}
