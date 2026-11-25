import common.CommonClass;
import common.LogType;
import layout.PrinterService;
import server.PrinterTcpSocketServer;
import server.PrinterWebSocketServer;
import utils.DataJsonUtil;
import utils.RegUtil;
import utils.SingleInstanceLock;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {

        SingleInstanceLock.Result lockResult;

        try {
            DataJsonUtil.read();
            lockResult = SingleInstanceLock.tryAcquire(CommonClass.lockPort);
        } catch (RuntimeException e) {
            exitWithStartupError("启动检查失败: " + e + "\n检查 data.json 后重试");
            return;
        }

//        if (lockResult == SingleInstanceLock.Result.ALREADY_RUNNING) {
//            JOptionPane.showMessageDialog(null, "打印服务已在运行", "提示", JOptionPane.WARNING_MESSAGE);
//            System.exit(0);
//        }
        if (lockResult != SingleInstanceLock.Result.ACQUIRED) {
            JOptionPane.showMessageDialog(null, "打印服务已在运行或者进程端口被占用，请检查", "提示", JOptionPane.WARNING_MESSAGE);
            System.exit(0);
        }

        if (!CommonClass.hideVisible) {
            CommonClass.PARENT_LAYOUT = new PrinterService();
            CommonClass.PARENT_LAYOUT.setVisible(true);
        } else {
            if (System.getProperty("os.name").toLowerCase().contains("windows")) {
                String regPath = System.getProperty("user.dir") + "\\ZMPrinterService.exe";
                int autoStart = CommonClass.auto_start ? 1 : 0;
                int result = RegUtil.INSTANCE.set_auto_start(autoStart, regPath);
                if (result == 0) {
                    CommonClass.saveLog(CommonClass.i18nMessage.getString("err.set_autoStart_permission"), LogType.ErrorData);
                }
            }
            int port = CommonClass.localPort == null ? 1808 : CommonClass.localPort;
            System.out.println(port + " " + CommonClass.localSN);
            if (CommonClass.tcp_receive) {
                PrinterTcpSocketServer tcp_server = new PrinterTcpSocketServer(port);
                try {
                    tcp_server.start_server();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            } else {
                PrinterWebSocketServer ws_server = new PrinterWebSocketServer(port);
                try {
                    ws_server.start_server();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    private static void exitWithStartupError(String message) {
        try {
            CommonClass.saveLog(message, LogType.ErrorData);
        }catch (Throwable logFailure) {
            System.out.println(logFailure.getMessage());
        }
        try {
            JOptionPane.showMessageDialog(null, message + "\n程序即将退出.", "Start Error", JOptionPane.ERROR_MESSAGE);
        }catch (Throwable logFailure) {
            System.out.println(logFailure.getMessage());
        }
        System.exit(1);
    }
}