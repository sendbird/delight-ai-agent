//
//  NotificationService.swift
//  NotificationService
//
//  Created by Tez Park on 2022/04/15.
//  Copyright © 2022 SendBird, Inc. All rights reserved.
//

import UserNotifications

class NotificationService: UNNotificationServiceExtension {
    // Storage for the completion handler and content.
    var contentHandler: ((UNNotificationContent) -> Void)?
    var bestAttemptContent: UNMutableNotificationContent?
    
    override func didReceive(_ request: UNNotificationRequest, withContentHandler contentHandler: @escaping (UNNotificationContent) -> Void) {
        self.contentHandler = contentHandler
        self.bestAttemptContent = (request.content.mutableCopy()
              as? UNMutableNotificationContent)
    }
    
    // Return something before time expires.
    override func serviceExtensionTimeWillExpire() {
       if let contentHandler = contentHandler,
          let bestAttemptContent = bestAttemptContent {
          contentHandler(bestAttemptContent)
       }
    }
}
