package com.iuc.manager.util;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class SkeletonLoader {

    public static Node createSkeleton(double width, double height) {
        Rectangle skeleton = new Rectangle(width, height);
        skeleton.setFill(Color.LIGHTGRAY);
        skeleton.setArcWidth(10);
        skeleton.setArcHeight(10);

        FadeTransition fade = new FadeTransition(Duration.seconds(0.8), skeleton);
        fade.setFromValue(0.5);
        fade.setToValue(1.0);
        fade.setAutoReverse(true);
        fade.setCycleCount(Animation.INDEFINITE);
        fade.play();

        return skeleton;
    }
    
    public static void applySkeleton(Pane container, int items, double width, double height) {
        container.getChildren().clear();
        javafx.scene.layout.VBox placeholder = new javafx.scene.layout.VBox(10);
        for(int i=0; i<items; i++) {
            placeholder.getChildren().add(createSkeleton(width, height));
        }
        container.getChildren().add(placeholder);
    }
}
