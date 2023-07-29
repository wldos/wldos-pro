/*
 * Copyright (c) 2020 - 2023 wldos.com. All rights reserved.
 * Licensed under the Apache License, Version 2.0 or a commercial license.
 * For Apache License Version 2.0 see License in the project root for license information.
 * For commercial licenses see term.md or https://www.wldos.com
 */

package com.wldos;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;

import com.wldos.common.utils.ShellUtils;
import com.wldos.common.utils.TarGzUtils;
import com.wldos.common.utils.ZipUtils;

/**
 * 发行tar.gz包wldos程序。
 *
 * @author 树悉猿
 * @date 2023/3/10
 * @version 1.0
 */
public class ReleaseToTarGz {
	public static void main(String[] args) throws IOException {
		PrintStream out = System.out;
		String userDir = System.getProperty("user.dir");
		String srcEnd = userDir + File.separator + "wldos-web" + File.separator + "target" + File.separator + "wldos";

		File zipFile = new File(srcEnd + ".tar.gz");

		if (!zipFile.exists()) {
			zipFile.delete();
			out.println("[INFO] 历史存档压缩包清理完成…………");
		}

		// 输入前端打包源位置、后端打包源位置，执行zip压缩或tar.gz压缩，保存压缩包到指定的位置。
		String srcFront = "C:/ideaspace/wldos-pro/dist";

		// copy前端源文件到后端指定目录下
		String dstCopy = srcEnd + "/dist";
		File dstFile = new File(dstCopy);
		if (!dstFile.exists())
			dstFile.mkdirs();
		ShellUtils.execShell("xcopy \"" + srcFront + "\" \"" + dstCopy + "\" /y /s ", true);
		out.println("[INFO] 前端发行包复制完成…………");

		// copy附件存储目录到后端指定目录下
		String srcAtt = userDir + File.separator + "wldos-web" + File.separator + "store";
		String fileCopy = srcEnd + "/store";
		File dstAttach = new File(fileCopy);
		if (!dstAttach.exists())
			dstAttach.mkdirs();
		ShellUtils.execShell("xcopy \"" + srcAtt + "\" \"" + fileCopy + "\" /y /s ", true);
		out.println("[INFO] 附件目录复制完成…………");

		OutputStream zipOut = null;

		String target = userDir + File.separator + "wldos-web" + File.separator + "target" + File.separator + "wldos.tar.gz";
		try {
			zipOut = new FileOutputStream(target);
			TarGzUtils.compress(srcEnd, target);
		}
		catch (Exception e) {
			if (zipOut != null)
				zipOut.close();
		}
		finally {
			if (zipOut != null)
				zipOut.close();
		}

		// 删掉前端源文件
		ZipUtils.delDir(srcEnd + File.separator + "dist");
	}
}
