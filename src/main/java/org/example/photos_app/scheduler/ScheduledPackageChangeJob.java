//package org.example.photos_app.scheduler;
//
//import lombok.RequiredArgsConstructor;
//import org.example.photos_app.model.SubscriptionPackage;
//import org.example.photos_app.model.User;
//import org.example.photos_app.model.enums.UserActionType;
//import org.example.photos_app.repository.UserRepository;
//import org.example.photos_app.service.UserActionLogService;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.LocalDateTime;
//import java.util.List;
//
//@Component
//@RequiredArgsConstructor
//public class ScheduledPackageChangeJob {
//
//    private final UserRepository userRepository;
//    private final UserActionLogService userActionLogService;
//
//    @Scheduled(cron = "0 0 0 * * *")
//    @Transactional
//    public void applyScheduledPackageChanges() {
//        LocalDateTime now = LocalDateTime.now();
//
//        List<User> usersToUpdate =
//                userRepository.findReadyForPackageActivation(now);
//
//        for (User user : usersToUpdate) {
//            SubscriptionPackage newPack = user.getRequestedSubscriptionPackage();
//
//            user.setSubscriptionPackage(newPack);
//            user.setRequestedSubscriptionPackage(null);
//            user.setRequestedPackageEffectiveDate(null);
//
//            userRepository.save(user);
//
//            userActionLogService.log(
//                    user,
//                    UserActionType.CHANGE_PACKAGE,
//                    "Scheduled package change applied to " + newPack.getName(),
//                    null
//            );
//        }
//    }
//}
