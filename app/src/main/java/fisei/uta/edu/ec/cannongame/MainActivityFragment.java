package fisei.uta.edu.ec.cannongame;

import android.media.AudioManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class MainActivityFragment extends Fragment {

    private CannonView cannonView;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_main,
                container,
                false
        );

        cannonView =
                view.findViewById(R.id.cannonView);

        return view;
    }

    @Override
    public void onActivityCreated(
            @Nullable Bundle savedInstanceState) {

        super.onActivityCreated(savedInstanceState);

        if (getActivity() != null) {

            getActivity().setVolumeControlStream(
                    AudioManager.STREAM_MUSIC
            );
        }
    }

    @Override
    public void onPause() {

        super.onPause();

        if (cannonView != null) {
            cannonView.stopGame();
        }
    }

    @Override
    public void onDestroy() {

        super.onDestroy();

        if (cannonView != null) {
            cannonView.releaseResources();
        }
    }
}