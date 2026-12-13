import { CardDemoApi } from '../api/endpoints';
import MenuScreen from './MenuScreen';

/** COMEN01 / COMEN01C. */
export default function MainMenu() {
  return <MenuScreen tranId="CM00" program="COMEN01C" title="Main Menu" load={CardDemoApi.mainMenu} select={CardDemoApi.selectMain} />;
}
